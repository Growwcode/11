package com.playnova.modules.users.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.auth.model.PrincipalType;
import com.playnova.modules.users.dto.UpdateProfileRequest;
import com.playnova.modules.users.dto.UserProfileResponse;
import com.playnova.modules.users.model.User;
import com.playnova.modules.users.repository.UserRepository;
import com.playnova.security.AuthPrincipal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public UserProfileResponse getMe(AuthPrincipal principal) {
		User user = requireUser(principal);
		return toResponse(user);
	}

	public UserProfileResponse updateMe(AuthPrincipal principal, UpdateProfileRequest request) {
		User user = requireUser(principal);
		if (request.getFullName() != null && !request.getFullName().isBlank()) {
			user.setFullName(request.getFullName().trim());
		}
		if (request.getEmail() != null && !request.getEmail().isBlank()) {
			user.setEmail(request.getEmail().trim().toLowerCase());
			user.setEmailVerified(false);
		}
		if (request.getAvatar() != null) {
			user.setAvatar(request.getAvatar());
		}
		return toResponse(userRepository.save(user));
	}

	public List<Map<String, Object>> activity(AuthPrincipal principal) {
		requireUser(principal);
		return List.of(
				Map.of(
						"type", "ACCOUNT",
						"message", "Account authenticated successfully",
						"category", "auth"
				)
		);
	}

	public Map<String, Object> points(AuthPrincipal principal) {
		requireUser(principal);
		return Map.of(
				"fantasyPoints", 0,
				"predictionPoints", 0,
				"challengePoints", 0,
				"achievementPoints", 0,
				"totalPoints", 0,
				"note", "Points are non-transferable and non-redeemable. Ledger activates with competition modules."
		);
	}

	public List<Map<String, Object>> achievements(AuthPrincipal principal) {
		requireUser(principal);
		return List.of();
	}

	private User requireUser(AuthPrincipal principal) {
		if (principal.getPrincipalType() != PrincipalType.USER) {
			throw new PlaynovaException(ErrorCode.FORBIDDEN, "User profile is only available to players", HttpStatus.FORBIDDEN);
		}
		return userRepository.findByIdAndSoftDeletedFalse(principal.getId())
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "User not found", HttpStatus.NOT_FOUND));
	}

	private UserProfileResponse toResponse(User user) {
		return new UserProfileResponse(
				user.getId(),
				user.getFullName(),
				user.getMobile(),
				user.getEmail(),
				user.getAvatar(),
				user.getStatus().name(),
				user.isEmailVerified(),
				user.isMobileVerified(),
				user.getRoles(),
				user.getLastLoginAt(),
				user.getCreatedAt()
		);
	}
}
