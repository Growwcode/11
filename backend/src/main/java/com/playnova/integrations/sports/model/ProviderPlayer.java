package com.playnova.integrations.sports.model;

public record ProviderPlayer(
		String externalPlayerId,
		String sportCode,
		String teamShortName,
		String fullName,
		String role,
		double credits
) {
}
