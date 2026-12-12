package com.playnova.modules.matches.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record MatchResponse(
		String id,
		String sportId,
		String sportCode,
		String sportName,
		String competitionId,
		String competitionName,
		String homeTeamId,
		String homeTeamName,
		String homeTeamShortName,
		String awayTeamId,
		String awayTeamName,
		String awayTeamShortName,
		Instant startTime,
		String venue,
		String status,
		String legalApprovalStatus,
		boolean published,
		String dataProvider,
		String externalMatchId,
		int resultVersion,
		Map<String, Object> score,
		Map<String, Object> fantasyConfig,
		List<String> squadPlayerIds,
		String notes
) {
}
