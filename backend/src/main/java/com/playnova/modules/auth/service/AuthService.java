package com.playnova.modules.auth.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.auth.dto.AuthResponse;
import com.playnova.modules.auth.dto.SendOtpRequest;
import com.playnova.modules.auth.dto.VerifyOtpRequest;
import com.playnova.modules.auth.model.PrincipalType;
import com.playnova.modules.auth.model.UserSession;
import com.playnova.modules.auth.repository.AdminUserRepository;
import com.playnova.modules.users.model.User;
import com.playnova.modules.users.model.UserConsent;
import com.playnova.modules.users.model.UserStatus;
import com.playnova.modules.users.repository.UserConsentRepository;
import com.playnova.modules.users.repository.UserRepository;
import com.playnova.security.AuthPrincipal;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

	private final OtpService otpService;
	private final UserRepository userRepository;
	private final UserConsentRepository consentRepository;
	private final AdminUserRepository adminUserRepository;
	private final JwtService jwtService;
	private final SessionService sessionService;

	public AuthService(
			OtpService otpService,
			UserRepository userRepository,
			UserConsentRepository consentRepository,
			AdminUserRepository adminUserRepository,
			JwtService jwtService,
			SessionService sessionService
	) {
		this.otpService = otpService;
		this.userRepository = userRepository;
		this.consentRepository = consentRepository;
		this.adminUserRepository = adminUserRepository;
		this.jwtService = jwtService;
		this.sessionService = sessionService;
	}

	public void sendOtp(SendOtpRequest request, String ipAddress) {
		String purpose = request.getPurpose().toUpperCase();
		boolean exists = userRepository.existsByMobileAndSoftDeletedFalse(request.getMobile());

		if ("REGISTER".equals(purpose) && exists) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Account already exists. Please login.", HttpStatus.CONFLICT);
		}
		if (("LOGIN".equals(purpose) || "RECOVERY".equals(purpose)) && !exists) {
			throw new PlaynovaException(ErrorCode.NOT_FOUND, "No account found for this mobile number", HttpStatus.NOT_FOUND);
		}

		otpService.sendOtp(request.getMobile(), purpose, ipAddress == null ? "unknown" : ipAddress);
	}

	public TokenPair verifyOtp(VerifyOtpRequest request, String ipAddress, String userAgent) {
		String purpose = request.getPurpose().toUpperCase();
		otpService.verifyOtp(request.getMobile(), purpose, request.getOtp());

		User user;
		if ("REGISTER".equals(purpose)) {
			if (request.getFullName() == null || request.getFullName().isBlank()) {
				throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Full name is required for registration", HttpStatus.BAD_REQUEST);
			}
			if (!Boolean.TRUE.equals(request.getTermsAccepted()) || !Boolean.TRUE.equals(request.getPrivacyAccepted())) {
				throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Terms and privacy consent is required", HttpStatus.BAD_REQUEST);
			}
			if (userRepository.existsByMobileAndSoftDeletedFalse(request.getMobile())) {
				throw new PlaynovaException(ErrorCode.CONFLICT, "Account already exists", HttpStatus.CONFLICT);
			}
			user = new User();
			user.setMobile(request.getMobile());
			user.setFullName(request.getFullName().trim());
			user.setMobileVerified(true);
			user.setStatus(UserStatus.ACTIVE);
			user.setRoles(List.of("USER"));
			user = userRepository.save(user);
			saveConsent(user.getId(), "TERMS", ipAddress, userAgent);
			saveConsent(user.getId(), "PRIVACY", ipAddress, userAgent);
		} else {
			user = userRepository.findByMobileAndSoftDeletedFalse(request.getMobile())
					.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "User not found", HttpStatus.NOT_FOUND));
			if (user.getStatus() == UserStatus.SUSPENDED) {
				throw new PlaynovaException(ErrorCode.FORBIDDEN, "Account is suspended", HttpStatus.FORBIDDEN);
			}
			user.setMobileVerified(true);
		}

		user.setLastLoginAt(Instant.now());
		userRepository.save(user);
		return issueUserTokens(user, ipAddress, userAgent);
	}

	public TokenPair refresh(String refreshToken, String ipAddress, String userAgent) {
		if (refreshToken == null || refreshToken.isBlank()) {
			throw new PlaynovaException(ErrorCode.UNAUTHORIZED, "Refresh token missing", HttpStatus.UNAUTHORIZED);
		}
		UserSession previous = sessionService.rotate(refreshToken, userAgent, ipAddress);
		String newRefresh = sessionService.issueRotatedRefreshToken(previous, userAgent, ipAddress);

		AuthPrincipal principal = loadPrincipal(previous.getPrincipalId(), previous.getPrincipalType());
		String accessToken = jwtService.createAccessToken(principal);
		return new TokenPair(toAuthResponse(principal, accessToken), newRefresh);
	}

	public void logout(String refreshToken, AuthPrincipal principal) {
		sessionService.revoke(refreshToken);
		if (principal != null) {
			// keep other devices active; full revoke available later via account settings
		}
	}

	public AuthResponse me(AuthPrincipal principal) {
		return toAuthResponse(principal, null);
	}

	public TokenPair issueUserTokens(User user, String ipAddress, String userAgent) {
		AuthPrincipal principal = new AuthPrincipal(
				user.getId(),
				user.getMobile(),
				PrincipalType.USER,
				user.getRoles(),
				List.of(),
				user.getStatus() == UserStatus.ACTIVE
		);
		String accessToken = jwtService.createAccessToken(principal);
		String refreshToken = sessionService.createRefreshToken(user.getId(), PrincipalType.USER, userAgent, ipAddress);
		return new TokenPair(toAuthResponse(principal, accessToken), refreshToken);
	}

	private AuthPrincipal loadPrincipal(String id, PrincipalType type) {
		if (type == PrincipalType.ADMIN) {
			var admin = adminUserRepository.findById(id)
					.orElseThrow(() -> new PlaynovaException(ErrorCode.UNAUTHORIZED, "Admin not found", HttpStatus.UNAUTHORIZED));
			if (!admin.isActive()) {
				throw new PlaynovaException(ErrorCode.FORBIDDEN, "Admin account inactive", HttpStatus.FORBIDDEN);
			}
			return new AuthPrincipal(admin.getId(), admin.getEmail(), PrincipalType.ADMIN, admin.getRoles(), admin.getPermissions(), true);
		}
		User user = userRepository.findByIdAndSoftDeletedFalse(id)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.UNAUTHORIZED, "User not found", HttpStatus.UNAUTHORIZED));
		if (user.getStatus() != UserStatus.ACTIVE) {
			throw new PlaynovaException(ErrorCode.FORBIDDEN, "Account is not active", HttpStatus.FORBIDDEN);
		}
		return new AuthPrincipal(user.getId(), user.getMobile(), PrincipalType.USER, user.getRoles(), List.of(), true);
	}

	private AuthResponse toAuthResponse(AuthPrincipal principal, String accessToken) {
		String fullName = null;
		String mobile = null;
		String email = null;
		String avatar = null;

		if (principal.getPrincipalType() == PrincipalType.USER) {
			User user = userRepository.findByIdAndSoftDeletedFalse(principal.getId()).orElse(null);
			if (user != null) {
				fullName = user.getFullName();
				mobile = user.getMobile();
				email = user.getEmail();
				avatar = user.getAvatar();
			}
		} else {
			var admin = adminUserRepository.findById(principal.getId()).orElse(null);
			if (admin != null) {
				fullName = admin.getFullName();
				email = admin.getEmail();
			}
		}

		return new AuthResponse(
				accessToken,
				jwtService.getAccessTokenExpirySeconds(),
				"Bearer",
				principal.getPrincipalType().name(),
				new AuthResponse.PrincipalProfile(
						principal.getId(),
						fullName,
						mobile,
						email,
						avatar,
						principal.getRoles(),
						principal.getPermissions()
				)
		);
	}

	private void saveConsent(String userId, String type, String ip, String ua) {
		UserConsent consent = new UserConsent();
		consent.setUserId(userId);
		consent.setConsentType(type);
		consent.setVersion("v1");
		consent.setAccepted(true);
		consent.setIpAddress(ip);
		consent.setUserAgent(ua);
		consentRepository.save(consent);
	}

	public record TokenPair(AuthResponse authResponse, String refreshToken) {
	}
}
