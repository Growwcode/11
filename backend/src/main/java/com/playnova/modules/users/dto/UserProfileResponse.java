package com.playnova.modules.users.dto;

import java.time.Instant;
import java.util.List;

public record UserProfileResponse(
		String id,
		String fullName,
		String mobile,
		String email,
		String avatar,
		String status,
		boolean emailVerified,
		boolean mobileVerified,
		List<String> roles,
		Instant lastLoginAt,
		Instant createdAt
) {
}
