package com.playnova.modules.auth.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.auth.dto.AdminLoginRequest;
import com.playnova.modules.auth.dto.AuthResponse;
import com.playnova.modules.auth.model.AdminUser;
import com.playnova.modules.auth.model.PrincipalType;
import com.playnova.modules.auth.repository.AdminUserRepository;
import com.playnova.security.AuthPrincipal;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

	private final AdminUserRepository adminUserRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final SessionService sessionService;
	private final RateLimitService rateLimitService;

	public AdminAuthService(
			AdminUserRepository adminUserRepository,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			SessionService sessionService,
			RateLimitService rateLimitService
	) {
		this.adminUserRepository = adminUserRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.sessionService = sessionService;
		this.rateLimitService = rateLimitService;
	}

	public AuthService.TokenPair login(AdminLoginRequest request, String ipAddress, String userAgent) {
		rateLimitService.checkOrThrow(
				"admin:login:" + request.getEmail().toLowerCase() + ":" + (ipAddress == null ? "unknown" : ipAddress),
				10,
				java.time.Duration.ofMinutes(15)
		);

		AdminUser admin = adminUserRepository.findByEmailIgnoreCase(request.getEmail())
				.orElseThrow(() -> new PlaynovaException(ErrorCode.UNAUTHORIZED, "Invalid credentials", HttpStatus.UNAUTHORIZED));

		if (!admin.isActive() || !passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
			throw new PlaynovaException(ErrorCode.UNAUTHORIZED, "Invalid credentials", HttpStatus.UNAUTHORIZED);
		}

		admin.setLastLoginAt(Instant.now());
		adminUserRepository.save(admin);

		AuthPrincipal principal = new AuthPrincipal(
				admin.getId(),
				admin.getEmail(),
				PrincipalType.ADMIN,
				admin.getRoles(),
				admin.getPermissions(),
				true
		);
		String accessToken = jwtService.createAccessToken(principal);
		String refreshToken = sessionService.createRefreshToken(admin.getId(), PrincipalType.ADMIN, userAgent, ipAddress);

		AuthResponse response = new AuthResponse(
				accessToken,
				jwtService.getAccessTokenExpirySeconds(),
				"Bearer",
				PrincipalType.ADMIN.name(),
				new AuthResponse.PrincipalProfile(
						admin.getId(),
						admin.getFullName(),
						null,
						admin.getEmail(),
						null,
						admin.getRoles(),
						admin.getPermissions()
				)
		);
		return new AuthService.TokenPair(response, refreshToken);
	}
}
