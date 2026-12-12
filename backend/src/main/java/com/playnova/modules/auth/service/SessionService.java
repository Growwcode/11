package com.playnova.modules.auth.service;

import com.playnova.config.PlaynovaProperties;
import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.auth.model.PrincipalType;
import com.playnova.modules.auth.model.UserSession;
import com.playnova.modules.auth.repository.UserSessionRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

	private static final SecureRandom RANDOM = new SecureRandom();

	private final UserSessionRepository sessionRepository;
	private final TokenHashService tokenHashService;
	private final PlaynovaProperties properties;

	public SessionService(
			UserSessionRepository sessionRepository,
			TokenHashService tokenHashService,
			PlaynovaProperties properties
	) {
		this.sessionRepository = sessionRepository;
		this.tokenHashService = tokenHashService;
		this.properties = properties;
	}

	public String createRefreshToken(String principalId, PrincipalType type, String deviceInfo, String ipAddress) {
		String refreshToken = generateToken();
		UserSession session = new UserSession();
		session.setPrincipalId(principalId);
		session.setPrincipalType(type);
		session.setRefreshTokenHash(tokenHashService.sha256(refreshToken));
		session.setDeviceInfo(deviceInfo);
		session.setIpAddress(ipAddress);
		session.setRevoked(false);
		session.setExpiresAt(Instant.now().plusSeconds(properties.getSecurity().getJwt().getRefreshTokenExpiryDays() * 24 * 3600));
		session.setLastUsedAt(Instant.now());
		sessionRepository.save(session);
		return refreshToken;
	}

	public UserSession rotate(String rawRefreshToken, String deviceInfo, String ipAddress) {
		String hash = tokenHashService.sha256(rawRefreshToken);
		UserSession existing = sessionRepository.findByRefreshTokenHashAndRevokedFalse(hash)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.UNAUTHORIZED, "Invalid refresh token", HttpStatus.UNAUTHORIZED));

		if (existing.getExpiresAt().isBefore(Instant.now())) {
			existing.setRevoked(true);
			sessionRepository.save(existing);
			throw new PlaynovaException(ErrorCode.UNAUTHORIZED, "Refresh token expired", HttpStatus.UNAUTHORIZED);
		}

		existing.setRevoked(true);
		sessionRepository.save(existing);
		return existing;
	}

	public String issueRotatedRefreshToken(UserSession previous, String deviceInfo, String ipAddress) {
		return createRefreshToken(
				previous.getPrincipalId(),
				previous.getPrincipalType(),
				deviceInfo != null ? deviceInfo : previous.getDeviceInfo(),
				ipAddress != null ? ipAddress : previous.getIpAddress()
		);
	}

	public void revoke(String rawRefreshToken) {
		if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
			return;
		}
		sessionRepository.findByRefreshTokenHashAndRevokedFalse(tokenHashService.sha256(rawRefreshToken))
				.ifPresent(session -> {
					session.setRevoked(true);
					sessionRepository.save(session);
				});
	}

	public void revokeAll(String principalId) {
		List<UserSession> sessions = sessionRepository.findByPrincipalIdAndRevokedFalse(principalId);
		sessions.forEach(session -> session.setRevoked(true));
		sessionRepository.saveAll(sessions);
	}

	private String generateToken() {
		byte[] bytes = new byte[48];
		RANDOM.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}
}
