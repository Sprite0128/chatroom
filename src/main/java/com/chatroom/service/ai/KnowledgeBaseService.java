package com.chatroom.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeBaseService.class);

    @Value("${spring.ai.rag.knowledge-base.path:classpath:knowledge-base/**}")
    private String knowledgeBasePath;

    @Value("${spring.ai.rag.knowledge-base.top-k:3}")
    private int topK;

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url}")
    private String embeddingBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Map<String, List<EmbeddingEntry>> vectorStore = new ConcurrentHashMap<>();

    private static class EmbeddingEntry {
        String text;
        String source;
        float[] embedding;

        EmbeddingEntry(String text, String source, float[] embedding) {
            this.text = text;
            this.source = source;
            this.embedding = embedding;
        }
    }

    @PostConstruct
    public void init() {
        try {
            loadDocuments();
        } catch (Exception e) {
            log.error("初始化知识库失败", e);
        }
    }

    public void loadDocuments() throws IOException {
        log.info("开始加载知识库文档...");
        log.info("知识库路径: {}", knowledgeBasePath);

        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources(knowledgeBasePath);

        if (resources.length == 0) {
            log.warn("未找到知识库文档: {}", knowledgeBasePath);
            return;
        }

        log.info("找到 {} 个知识库文档", resources.length);

        for (Resource resource : resources) {
            try {
                String content = readResourceContent(resource);
                if (content.isEmpty()) {
                    continue;
                }

                List<String> chunks = splitIntoChunks(content);

                for (String chunk : chunks) {
                    if (chunk.trim().isEmpty()) {
                        continue;
                    }

                    float[] embedding = generateEmbedding(chunk.trim());

                    EmbeddingEntry entry = new EmbeddingEntry(chunk.trim(), resource.getFilename(), embedding);
                    vectorStore.merge("default", new ArrayList<>(List.of(entry)),
                        (existing, newEntries) -> {
                            existing.addAll(newEntries);
                            return existing;
                        });
                }

                log.info("已加载文档: {}, 分块数: {}", resource.getFilename(), chunks.size());
            } catch (Exception e) {
                log.error("加载文档失败: {}", resource.getFilename(), e);
            }
        }

        log.info("知识库加载完成, 总文档块数: {}", vectorStore.getOrDefault("default", List.of()).size());
    }

    private String readResourceContent(Resource resource) throws IOException {
        StringBuilder content = new StringBuilder();
        try (InputStream is = resource.getInputStream()) {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(is, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    private List<String> splitIntoChunks(String text) {
        List<String> chunks = new ArrayList<>();
        String[] lines = text.split("\n");

        StringBuilder currentChunk = new StringBuilder();
        int tokenCount = 0;
        int maxTokensPerChunk = 300;

        for (String line : lines) {
            int lineTokens = line.length() / 4;

            if (tokenCount + lineTokens > maxTokensPerChunk && currentChunk.length() > 0) {
                chunks.add(currentChunk.toString().trim());
                currentChunk = new StringBuilder();
                tokenCount = 0;
            }

            currentChunk.append(line).append("\n");
            tokenCount += lineTokens;
        }

        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }

        return chunks;
    }

    private float[] generateEmbedding(String text) {
        try {
            String url = embeddingBaseUrl + "/embeddings";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "embedding-2");
            requestBody.put("input", text);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode data = root.get("data");
            if (data != null && data.isArray() && data.size() > 0) {
                JsonNode embedding = data.get(0).get("embedding");
                if (embedding != null) {
                    float[] result = new float[embedding.size()];
                    for (int i = 0; i < embedding.size(); i++) {
                        result[i] = (float) embedding.get(i).asDouble();
                    }
                    return result;
                }
            }

            return new float[0];
        } catch (Exception e) {
            log.error("生成 embedding 失败: {}", e.getMessage());
            return new float[0];
        }
    }

    private float cosineSimilarity(float[] a, float[] b) {
        if (a.length == 0 || b.length == 0 || a.length != b.length) {
            return 0.0f;
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0 || normB == 0) {
            return 0.0f;
        }

        return (float) (dotProduct / (Math.sqrt(normA) * Math.sqrt(normB)));
    }

    public List<String> search(String query, int k) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        float[] queryEmbedding = generateEmbedding(query);
        if (queryEmbedding.length == 0) {
            return List.of();
        }

        List<EmbeddingEntry> entries = vectorStore.getOrDefault("default", List.of());

        return entries.stream()
                .map(entry -> {
                    float similarity = cosineSimilarity(queryEmbedding, entry.embedding);
                    return new AbstractMap.SimpleEntry<>(entry.text, similarity);
                })
                .sorted((a, b) -> Float.compare(b.getValue(), a.getValue()))
                .limit(k)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public String buildContext(String query, int k) {
        return buildContext(query, k, this.topK);
    }

    public String buildContext(String query, int k, int customTopK) {
        List<String> relevantDocs = search(query, customTopK > 0 ? customTopK : k);
        if (relevantDocs.isEmpty()) {
            return "";
        }

        StringBuilder context = new StringBuilder();
        context.append("【相关知识库内容】\n\n");
        for (int i = 0; i < relevantDocs.size(); i++) {
            context.append("--- 文档 ").append(i + 1).append(" ---\n");
            context.append(relevantDocs.get(i)).append("\n\n");
        }
        return context.toString();
    }

    public void addDocument(String text, String source) {
        try {
            float[] embedding = generateEmbedding(text.trim());
            EmbeddingEntry entry = new EmbeddingEntry(text.trim(), source, embedding);

            vectorStore.merge("default", new ArrayList<>(List.of(entry)),
                (existing, newEntries) -> {
                    existing.addAll(newEntries);
                    return existing;
                });

            log.info("添加文档到知识库: {}, 来源: {}", text.substring(0, Math.min(50, text.length())) + "...", source);
        } catch (Exception e) {
            log.error("添加文档失败: {}", e.getMessage());
        }
    }

    public void clear() {
        vectorStore.clear();
        log.info("知识库已清空");
    }
}