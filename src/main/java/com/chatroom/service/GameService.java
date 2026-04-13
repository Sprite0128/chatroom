package com.chatroom.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chatroom.entity.GameScore;
import com.chatroom.mapper.GameScoreMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameService extends ServiceImpl<GameScoreMapper, GameScore> {

    public void saveScore(Long userId, String username, String gameType, Integer score) {
        GameScore gameScore = new GameScore();
        gameScore.setUserId(userId);
        gameScore.setUsername(username);
        gameScore.setGameType(gameType);
        gameScore.setScore(score);
        this.save(gameScore);
    }

    public List<GameScore> getTopScores(String gameType, int limit) {
        QueryWrapper<GameScore> wrapper = new QueryWrapper<>();
        wrapper.eq("game_type", gameType)
               .orderByDesc("score")
               .last("LIMIT " + limit);
        return this.list(wrapper);
    }

    public List<GameScore> getUserBestScore(Long userId, String gameType) {
        QueryWrapper<GameScore> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("game_type", gameType)
               .orderByDesc("score")
               .last("LIMIT 1");
        return this.list(wrapper);
    }
}
