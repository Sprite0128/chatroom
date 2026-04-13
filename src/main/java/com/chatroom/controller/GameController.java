package com.chatroom.controller;

import com.chatroom.dto.Result;
import com.chatroom.entity.GameScore;
import com.chatroom.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @PostMapping("/score")
    public Result<Void> saveScore(
            @RequestParam Long userId,
            @RequestParam String username,
            @RequestParam String gameType,
            @RequestParam Integer score) {
        try {
            gameService.saveScore(userId, username, gameType, score);
            return Result.success("分数保存成功", null);
        } catch (Exception e) {
            return Result.error("保存分数失败: " + e.getMessage());
        }
    }

    @GetMapping("/leaderboard/{gameType}")
    public Result<List<GameScore>> getLeaderboard(
            @PathVariable String gameType,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<GameScore> scores = gameService.getTopScores(gameType, limit);
            return Result.success("获取排行榜成功", scores);
        } catch (Exception e) {
            return Result.error("获取排行榜失败: " + e.getMessage());
        }
    }

    @GetMapping("/user-best/{gameType}")
    public Result<GameScore> getUserBestScore(
            @RequestParam Long userId,
            @PathVariable String gameType) {
        try {
            List<GameScore> scores = gameService.getUserBestScore(userId, gameType);
            if (scores.isEmpty()) {
                return Result.success("暂无记录", null);
            }
            return Result.success("获取成功", scores.get(0));
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }
}
