package com.playnova.modules.auth.dto;

import java.util.List;

public record AuthResponse(
		String accessToken,
		long expiresIn,
		String tokenType,
		String principalType,
		PrincipalProfile principal
) {
	public record PrincipalProfile(
			String id,
			String fullName,
			String mobile,
			String email,
			String avatar,
			List<String> roles,
			List<String> permissions
	) {
	}
}
