package com.playnova.modules.auth.service;

import com.playnova.config.PlaynovaProperties;
import com.playnova.modules.auth.model.PrincipalType;
import com.playnova.security.AuthPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

	private final PlaynovaProperties properties;
	private final SecretKey secretKey;

	public JwtService(PlaynovaProperties properties) {
		this.properties = properties;
		byte[] keyBytes = properties.getSecurity().getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
		this.secretKey = Keys.hmacShaKeyFor(keyBytes);
	}

	public String createAccessToken(AuthPrincipal principal) {
		Instant now = Instant.now();
		Instant expiry = now.plusSeconds(properties.getSecurity().getJwt().getAccessTokenExpiryMinutes() * 60);
		return Jwts.builder()
				.id(UUID.randomUUID().toString())
				.subject(principal.getId())
				.claim("username", principal.getUsername())
				.claim("type", principal.getPrincipalType().name())
				.claim("roles", principal.getRoles())
				.claim("permissions", principal.getPermissions())
				.issuedAt(Date.from(now))
				.expiration(Date.from(expiry))
				.signWith(secretKey)
				.compact();
	}

	public AuthPrincipal parsePrincipal(String token) {
		Claims claims = Jwts.parser()
				.verifyWith(secretKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();

		@SuppressWarnings("unchecked")
		List<String> roles = claims.get("roles", List.class);
		@SuppressWarnings("unchecked")
		List<String> permissions = claims.get("permissions", List.class);

		return new AuthPrincipal(
				claims.getSubject(),
				claims.get("username", String.class),
				PrincipalType.valueOf(claims.get("type", String.class)),
				roles,
				permissions,
				true
		);
	}

	public long getAccessTokenExpirySeconds() {
		return properties.getSecurity().getJwt().getAccessTokenExpiryMinutes() * 60;
	}
}
