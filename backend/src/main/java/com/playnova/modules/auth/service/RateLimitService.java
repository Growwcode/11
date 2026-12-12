package com.playnova.modules.auth.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {

	private final StringRedisTemplate redis;

	public RateLimitService(StringRedisTemplate redis) {
		this.redis = redis;
	}

	public void checkOrThrow(String key, int maxAttempts, Duration window) {
		Long count = redis.opsForValue().increment(key);
		if (count != null && count == 1L) {
			redis.expire(key, window);
		}
		if (count != null && count > maxAttempts) {
			throw new PlaynovaException(
					ErrorCode.RATE_LIMITED,
					"Too many requests. Please try again later.",
					HttpStatus.TOO_MANY_REQUESTS
			);
		}
	}
}
