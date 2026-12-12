package com.playnova.modules.scoring.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.contests.model.ContestEntry;
import com.playnova.modules.contests.repository.ContestEntryRepository;
import com.playnova.modules.fantasy.model.FantasyTeam;
import com.playnova.modules.fantasy.repository.FantasyTeamRepository;
import com.playnova.modules.leaderboards.service.LeaderboardService;
import com.playnova.modules.matches.service.MatchService;
import com.playnova.modules.scoring.model.ScoreEvent;
import com.playnova.modules.scoring.repository.ScoreEventRepository;
import com.playnova.modules.scoring.repository.ScoringRuleRepository;
import com.playnova.modules.sports.model.Sport;
import com.playnova.modules.sports.service.SportService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class FantasyScoringService {

	private final ScoreEventRepository scoreEventRepository;
	private final ScoringRuleRepository scoringRuleRepository;
	private final FantasyTeamRepository fantasyTeamRepository;
	private final ContestEntryRepository contestEntryRepository;
	private final LeaderboardService leaderboardService;
	private final MatchService matchService;
	private final SportService sportService;

	public FantasyScoringService(
			ScoreEventRepository scoreEventRepository,
			ScoringRuleRepository scoringRuleRepository,
			FantasyTeamRepository fantasyTeamRepository,
			ContestEntryRepository contestEntryRepository,
			LeaderboardService leaderboardService,
			MatchService matchService,
			SportService sportService
	) {
		this.scoreEventRepository = scoreEventRepository;
		this.scoringRuleRepository = scoringRuleRepository;
		this.fantasyTeamRepository = fantasyTeamRepository;
		this.contestEntryRepository = contestEntryRepository;
		this.leaderboardService = leaderboardService;
		this.matchService = matchService;
		this.sportService = sportService;
	}

	public ScoreEvent recordEvent(String matchId, String playerId, String eventType, String idempotencyKey) {
		if (scoreEventRepository.findByIdempotencyKey(idempotencyKey).isPresent()) {
			return scoreEventRepository.findByIdempotencyKey(idempotencyKey).orElseThrow();
		}

		var match = matchService.getEntity(matchId);
		Sport sport = sportService.getById(match.getSportId());
		var rules = scoringRuleRepository.findBySportCodeAndActiveTrue(sport.getCode())
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Scoring rules not configured", HttpStatus.NOT_FOUND));

		Double points = rules.getEventPoints().get(eventType.toUpperCase());
		if (points == null) {
			throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Unknown scoring event: " + eventType, HttpStatus.BAD_REQUEST);
		}

		ScoreEvent event = new ScoreEvent();
		event.setMatchId(matchId);
		event.setPlayerId(playerId);
		event.setEventType(eventType.toUpperCase());
		event.setRawPoints(points);
		event.setScoringVersion(rules.getVersion());
		event.setIdempotencyKey(idempotencyKey);
		event.setSource("ADMIN");
		try {
			scoreEventRepository.save(event);
		} catch (DuplicateKeyException ex) {
			return scoreEventRepository.findByIdempotencyKey(idempotencyKey).orElseThrow();
		}

		recalculateMatch(matchId);
		return event;
	}

	public Map<String, Object> recalculateMatch(String matchId) {
		List<ScoreEvent> events = scoreEventRepository.findByMatchId(matchId);
		Map<String, Double> playerPoints = new HashMap<>();
		for (ScoreEvent event : events) {
			playerPoints.merge(event.getPlayerId(), event.getRawPoints(), Double::sum);
		}

		List<FantasyTeam> teams = fantasyTeamRepository.findByMatchIdAndSoftDeletedFalse(matchId);
		for (FantasyTeam team : teams) {
			double total = 0;
			for (String playerId : team.getSelectedPlayers()) {
				double raw = playerPoints.getOrDefault(playerId, 0.0);
				if (playerId.equals(team.getCaptainId())) {
					raw *= 2.0;
				} else if (playerId.equals(team.getViceCaptainId())) {
					raw *= 1.5;
				}
				total += raw;
			}
			team.setPoints(total);
			fantasyTeamRepository.save(team);

			List<ContestEntry> entries = contestEntryRepository.findByMatchId(matchId).stream()
					.filter(e -> team.getId().equals(e.getFantasyTeamId()))
					.toList();
			for (ContestEntry entry : entries) {
				entry.setPoints(total);
				contestEntryRepository.save(entry);
				leaderboardService.setContestScore(entry.getContestId(), entry.getUserId(), total);
			}
		}

		return Map.of(
				"matchId", matchId,
				"teamsScored", teams.size(),
				"events", events.size(),
				"playerPoints", playerPoints
		);
	}
}
