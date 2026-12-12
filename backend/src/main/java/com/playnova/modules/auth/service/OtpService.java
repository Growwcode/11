package com.playnova.modules.auth.service;

import com.playnova.config.PlaynovaProperties;
import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.integrations.sms.SmsSender;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class OtpService {

	private static final Logger log = LoggerFactory.getLogger(OtpService.class);
	private static final SecureRandom RANDOM = new SecureRandom();

	private final StringRedisTemplate redis;
	private final PasswordEncoder passwordEncoder;
	private final SmsSender smsSender;
	private final RateLimitService rateLimitService;
	private final PlaynovaProperties properties;

	public OtpService(
			StringRedisTemplate redis,
			PasswordEncoder passwordEncoder,
			SmsSender smsSender,
			RateLimitService rateLimitService,
			PlaynovaProperties properties
	) {
		this.redis = redis;
		this.passwordEncoder = passwordEncoder;
		this.smsSender = smsSender;
		this.rateLimitService = rateLimitService;
		this.properties = properties;
	}

	public void sendOtp(String mobile, String purpose, String ipAddress) {
		rateLimitService.checkOrThrow("otp:rate:ip:" + ipAddress, 20, Duration.ofMinutes(15));
		rateLimitService.checkOrThrow("otp:rate:mobile:" + mobile, 5, Duration.ofMinutes(15));

		String otp = generateOtp();
		String hash = passwordEncoder.encode(otp);
		String key = otpKey(mobile, purpose);
		redis.opsForValue().set(key, hash + "|" + 0, properties.getSecurity().getOtp().getExpiryMinutes(), TimeUnit.MINUTES);

		smsSender.sendOtp(mobile, "Your PLAYNOVA verification code is " + otp + ". Valid for "
				+ properties.getSecurity().getOtp().getExpiryMinutes() + " minutes.");

		if (properties.getSecurity().getOtp().isLogCodeInDev()) {
			log.warn("DEV ONLY — OTP for {} ({}): {}", mobile, purpose, otp);
		}
	}

	public void verifyOtp(String mobile, String purpose, String rawOtp) {
		String key = otpKey(mobile, purpose);
		String stored = redis.opsForValue().get(key);
		if (stored == null) {
			throw new PlaynovaException(ErrorCode.UNAUTHORIZED, "OTP expired or not found", HttpStatus.UNAUTHORIZED);
		}

		String[] parts = stored.split("\\|", 2);
		String hash = parts[0];
		int attempts = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
		int maxAttempts = properties.getSecurity().getOtp().getMaxAttempts();

		if (attempts >= maxAttempts) {
			redis.delete(key);
			throw new PlaynovaException(ErrorCode.RATE_LIMITED, "OTP attempt limit exceeded", HttpStatus.TOO_MANY_REQUESTS);
		}

		if (!passwordEncoder.matches(rawOtp, hash)) {
			attempts += 1;
			Long ttl = redis.getExpire(key, TimeUnit.SECONDS);
			if (ttl != null && ttl > 0) {
				redis.opsForValue().set(key, hash + "|" + attempts, ttl, TimeUnit.SECONDS);
			}
			throw new PlaynovaException(ErrorCode.UNAUTHORIZED, "Invalid OTP", HttpStatus.UNAUTHORIZED);
		}

		redis.delete(key);
	}

	private String generateOtp() {
		String fixed = properties.getSecurity().getOtp().getDevFixedCode();
		if (fixed != null && !fixed.isBlank() && properties.getSecurity().getOtp().isLogCodeInDev()) {
			return fixed;
		}
		int value = 100000 + RANDOM.nextInt(900000);
		return String.valueOf(value);
	}

	private String otpKey(String mobile, String purpose) {
		return "otp:" + purpose + ":" + mobile;
	}
}
