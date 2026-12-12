package com.playnova.integrations.sports.model;

public record ProviderTeam(
		String externalTeamId,
		String sportCode,
		String name,
		String shortName,
		String city
) {
}
