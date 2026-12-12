package com.playnova.modules.leaderboards.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

@Service
public class LeaderboardService {

	private final StringRedisTemplate redis;

	public LeaderboardService(StringRedisTemplate redis) {
		this.redis = redis;
	}

	public void upsertContestScore(String contestId, String userId, double points) {
		redis.opsForZSet().add(contestKey(contestId), userId, points);
		redis.opsForZSet().incrementScore(fantasyGlobalKey(), userId, 0);
	}

	public void setContestScore(String contestId, String userId, double points) {
		Double previous = redis.opsForZSet().score(contestKey(contestId), userId);
		redis.opsForZSet().add(contestKey(contestId), userId, points);
		double delta = points - (previous == null ? 0 : previous);
		redis.opsForZSet().incrementScore(fantasyGlobalKey(), userId, delta);
	}

	public List<LeaderboardRow> contestLeaderboard(String contestId, int limit) {
		return toRows(redis.opsForZSet().reverseRangeWithScores(contestKey(contestId), 0, Math.max(0, limit - 1)));
	}

	public List<LeaderboardRow> fantasyGlobal(int limit) {
		return toRows(redis.opsForZSet().reverseRangeWithScores(fantasyGlobalKey(), 0, Math.max(0, limit - 1)));
	}

	private List<LeaderboardRow> toRows(Set<ZSetOperations.TypedTuple<String>> tuples) {
		List<LeaderboardRow> rows = new ArrayList<>();
		if (tuples == null) {
			return rows;
		}
		int rank = 1;
		for (ZSetOperations.TypedTuple<String> tuple : tuples) {
			rows.add(new LeaderboardRow(rank++, tuple.getValue(), tuple.getScore() == null ? 0 : tuple.getScore()));
		}
		return rows;
	}

	private String contestKey(String contestId) {
		return "lb:contest:" + contestId;
	}

	private String fantasyGlobalKey() {
		return "lb:fantasy:global";
	}

	public record LeaderboardRow(int rank, String userId, double points) {
	}
}
