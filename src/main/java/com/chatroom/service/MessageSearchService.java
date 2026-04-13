package com.chatroom.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MultiMatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import com.chatroom.document.MessageDocument;
import com.chatroom.dto.MessageSearchResult;
import com.chatroom.entity.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageSearchService {

    private final ElasticsearchClient esClient;

    private static final String INDEX_NAME = MessageDocument.INDEX_NAME;

    /**
     * 与前端 `value-format="YYYY-MM-DDTHH:mm:ss"` 对齐（不带时区）。
     *
     * 说明：ES 的 date 字段默认接受 ISO8601 时间。为了避免不同环境下
     * LocalDateTime -> JSON 序列化格式不一致，这里统一手动格式化。
     */
    private static final DateTimeFormatter ES_DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * 默认时区：用于构造兜底时间范围（仅用于查询字符串格式化，不改变数据库时间存储）。
     */
    private static final ZoneId DEFAULT_ZONE_ID = ZoneId.systemDefault();

    @PostConstruct
    public void initIndex() {
        try {
            boolean exists = esClient.indices().exists(
                ExistsRequest.of(e -> e.index(INDEX_NAME))
            ).value();

            if (!exists) {
                esClient.indices().create(CreateIndexRequest.of(c -> c
                    .index(INDEX_NAME)
                    .mappings(m -> m
                        .properties("id", p -> p.long_(l -> l))
                        .properties("chatroomId", p -> p.long_(l -> l))
                        .properties("senderId", p -> p.long_(l -> l))
                        .properties("senderUsername", p -> p.keyword(k -> k))
                        .properties("content", p -> p.text(t -> t.analyzer("standard")))
                        .properties("messageType", p -> p.integer(i -> i))
                        .properties("createdTime", p -> p.date(d -> d))
                    )
                ));
                log.info("ES索引 [{}] 创建成功", INDEX_NAME);
            }
        } catch (IOException e) {
            log.error("ES索引初始化失败: {}", e.getMessage());
        }
    }

    public void indexMessage(Message message, String senderUsername) {
        System.out.println("===== indexMessage called for messageId=" + message.getId() + " =====");
        try {
            MessageDocument doc = new MessageDocument();
            doc.setId(message.getId());
            doc.setChatroomId(message.getChatroomId());
            doc.setSenderId(message.getSenderId());
            doc.setSenderUsername(senderUsername);
            doc.setContent(message.getContent());
            doc.setMessageType(message.getMessageType());
            doc.setCreatedTime(message.getCreatedTime());

            esClient.index(IndexRequest.of(i -> i
                .index(INDEX_NAME)
                .id(String.valueOf(message.getId()))
                .document(doc)
            ));
        } catch (Exception e) {
            // Slf4j：第二个参数直接传 Throwable 可输出堆栈
            log.error("消息索引失败: {}", e.getMessage(), e);
        }
    }

    public void batchIndexMessages(List<Message> messages, Map<Long, String> userMap) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        try {
            BulkRequest.Builder bulkBuilder = new BulkRequest.Builder();

            for (Message message : messages) {
                MessageDocument doc = new MessageDocument();
                doc.setId(message.getId());
                doc.setChatroomId(message.getChatroomId());
                doc.setSenderId(message.getSenderId());
                doc.setSenderUsername(userMap.getOrDefault(message.getSenderId(), "未知用户"));
                doc.setContent(message.getContent());
                doc.setMessageType(message.getMessageType());
                doc.setCreatedTime(message.getCreatedTime());

                bulkBuilder.operations(op -> op
                    .index(idx -> idx
                        .index(INDEX_NAME)
                        .id(String.valueOf(message.getId()))
                        .document(doc)
                    )
                );
            }

            BulkResponse response = esClient.bulk(bulkBuilder.build());
            if (response.errors()) {
                log.error("批量索引存在错误");
            } else {
                log.info("批量索引 {} 条消息成功", messages.size());
            }
        } catch (IOException e) {
            log.error("批量索引失败: {}", e.getMessage());
        }
    }

    public List<MessageSearchResult> searchMessages(String keyword, Long chatroomId,
                                                    LocalDateTime startTime, LocalDateTime endTime,
                                                    int from, int size) {
        try {
            BoolQuery.Builder boolQuery = new BoolQuery.Builder();

            boolean hasCondition = false;
            if (keyword != null && !keyword.trim().isEmpty()) {
                boolQuery.must(Query.of(q -> q
                    .multiMatch(MultiMatchQuery.of(mm -> mm
                        .query(keyword)
                        .fields("content^2", "senderUsername")
                        .fuzziness("AUTO")
                    ))
                ));
                hasCondition = true;
            }

            if (chatroomId != null) {
                boolQuery.filter(Query.of(q -> q
                    .term(t -> t.field("chatroomId").value(chatroomId))
                ));
                hasCondition = true;
            }

            if (startTime != null || endTime != null) {
                // 统一使用 ISO_LOCAL_DATE_TIME，避免 ES 端 date 解析差异导致范围查询失效
                String start = startTime != null
                        ? startTime.format(ES_DATE_TIME_FORMATTER)
                        : ZonedDateTime.ofInstant(new Date(0).toInstant(), DEFAULT_ZONE_ID)
                            .toLocalDateTime()
                            .format(ES_DATE_TIME_FORMATTER);
                String end = endTime != null
                        ? endTime.format(ES_DATE_TIME_FORMATTER)
                        : LocalDateTime.of(2099, 12, 31, 23, 59, 59)
                            .format(ES_DATE_TIME_FORMATTER);
                boolQuery.filter(Query.of(q -> q
                    // RangeQuery 是一个“字段 -> 具体类型范围(date/number/...)”的变体，
                    // 因此这里需要使用 `r.date(...)` 指定 date 范围。
                    .range(r -> r
                        .date(d -> d
                            .field("createdTime")
                            // 显式指定 format，避免 ES 按 epoch_millis 等其他格式解释
                            .format("strict_date_time||strict_date_time_no_millis||yyyy-MM-dd'T'HH:mm:ss")
                            .gte(start)
                            .lte(end)
                        )
                    )
                ));
                hasCondition = true;
            }

            // 如果只有日期过滤，用 match_all 查询
            Query query;
            if (!hasCondition) {
                query = Query.of(q -> q.matchAll(m -> m));
            } else {
                query = Query.of(q -> q.bool(boolQuery.build()));
            }

            // 执行搜索
            SearchRequest.Builder searchBuilder = new SearchRequest.Builder()
                .index(INDEX_NAME)
                .query(query)
                .highlight(h -> h
                    .fields("content", HighlightField.of(hf -> hf
                        .preTags("<em>")
                        .postTags("</em>")
                    ))
                )
                .from(from)
                .size(size);

            SearchResponse<MessageDocument> response = esClient.search(searchBuilder.build(), MessageDocument.class);

            List<MessageSearchResult> results = new ArrayList<>();
            for (Hit<MessageDocument> hit : response.hits().hits()) {
                MessageSearchResult result = new MessageSearchResult();
                MessageDocument doc = hit.source();
                if (doc != null) {
                    result.setId(doc.getId());
                    result.setChatroomId(doc.getChatroomId());
                    result.setSenderId(doc.getSenderId());
                    result.setSenderUsername(doc.getSenderUsername());
                    result.setRawContent(doc.getContent());
                    result.setCreatedTime(doc.getCreatedTime());
                    result.setScore(hit.score());

                    if (hit.highlight() != null && hit.highlight().containsKey("content")) {
                        result.setContent(String.join("...", hit.highlight().get("content")));
                    } else {
                        result.setContent(doc.getContent());
                    }
                    results.add(result);
                }
            }

            return results;
        } catch (IOException e) {
            log.error("搜索失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public void deleteMessage(Long messageId) {
        try {
            esClient.delete(DeleteRequest.of(d -> d
                .index(INDEX_NAME)
                .id(String.valueOf(messageId))
            ));
        } catch (IOException e) {
            log.error("删除索引失败: {}", e.getMessage());
        }
    }
}