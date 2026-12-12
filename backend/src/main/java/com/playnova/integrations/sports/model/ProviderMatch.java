package com.playnova.integrations.sports.model;

import java.time.Instant;

public record ProviderMatch(
		String externalMatchId,
		String sportCode,
		String competitionCode,
		String homeTeamShortName,
		String awayTeamShortName,
		Instant startTime,
		String venue,
		String status
) {
}
