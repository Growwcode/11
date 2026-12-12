package com.playnova.modules.matches.service;

import com.playnova.config.PlaynovaProperties;
import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.competitions.model.Competition;
import com.playnova.modules.competitions.service.CompetitionService;
import com.playnova.modules.matches.dto.CreateMatchRequest;
import com.playnova.modules.matches.dto.MatchResponse;
import com.playnova.modules.matches.model.LegalApprovalStatus;
import com.playnova.modules.matches.model.Match;
import com.playnova.modules.matches.model.MatchStatus;
import com.playnova.modules.matches.repository.MatchRepository;
import com.playnova.modules.sports.model.Sport;
import com.playnova.modules.sports.service.SportService;
import com.playnova.modules.teams.model.RealTeam;
import com.playnova.modules.teams.service.TeamService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class MatchService {

	private final MatchRepository matchRepository;
	private final SportService sportService;
	private final CompetitionService competitionService;
	private final TeamService teamService;
	private final PlaynovaProperties properties;

	public MatchService(
			MatchRepository matchRepository,
			SportService sportService,
			CompetitionService competitionService,
			TeamService teamService,
			PlaynovaProperties properties
	) {
		this.matchRepository = matchRepository;
		this.sportService = sportService;
		this.competitionService = competitionService;
		this.teamService = teamService;
		this.properties = properties;
	}

	public Page<MatchResponse> listPublished(String sportId, String status, int page, int size) {
		PageRequest pageable = PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.ASC, "startTime"));
		Page<Match> matches;
		MatchStatus parsedStatus = parseStatus(status);
		if (sportId != null && !sportId.isBlank() && parsedStatus != null) {
			matches = matchRepository.findByPublishedTrueAndSportIdAndStatus(sportId, parsedStatus, pageable);
		} else if (sportId != null && !sportId.isBlank()) {
			matches = matchRepository.findByPublishedTrueAndSportId(sportId, pageable);
		} else if (parsedStatus != null) {
			matches = matchRepository.findByPublishedTrueAndStatus(parsedStatus, pageable);
		} else {
			matches = matchRepository.findByPublishedTrue(pageable);
		}
		return matches.map(this::toResponse);
	}

	public Page<MatchResponse> listAllAdmin(int page, int size) {
		return matchRepository.findAll(PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.DESC, "startTime")))
				.map(this::toResponse);
	}

	public List<MatchResponse> featured() {
		return matchRepository.findByPublishedTrueAndStatusInOrderByStartTimeAsc(
						List.of(MatchStatus.LIVE, MatchStatus.UPCOMING)
				).stream()
				.limit(8)
				.map(this::toResponse)
				.toList();
	}

	public MatchResponse getPublished(String id) {
		Match match = getEntity(id);
		if (!match.isPublished()) {
			throw new PlaynovaException(ErrorCode.NOT_FOUND, "Match not found", HttpStatus.NOT_FOUND);
		}
		return toResponse(match);
	}

	public MatchResponse getAdmin(String id) {
		return toResponse(getEntity(id));
	}

	public MatchResponse create(CreateMatchRequest request) {
		validateCreate(request);
		Match match = new Match();
		match.setSportId(request.getSportId());
		match.setCompetitionId(request.getCompetitionId());
		match.setHomeTeamId(request.getHomeTeamId());
		match.setAwayTeamId(request.getAwayTeamId());
		match.setStartTime(request.getStartTime());
		match.setVenue(request.getVenue());
		match.setSquadPlayerIds(request.getSquadPlayerIds() == null ? List.of() : request.getSquadPlayerIds());
		match.setFantasyConfig(request.getFantasyConfig() == null ? defaultFantasyConfig(request.getSportId()) : request.getFantasyConfig());
		match.setNotes(request.getNotes());
		match.setStatus(MatchStatus.UPCOMING);
		match.setLegalApprovalStatus(LegalApprovalStatus.DRAFT);
		match.setPublished(false);
		match.setDataProvider("MANUAL");
		return toResponse(matchRepository.save(match));
	}

	public MatchResponse updateStatus(String id, MatchStatus status) {
		Match match = getEntity(id);
		if (match.getStatus() == MatchStatus.COMPLETED && status != MatchStatus.COMPLETED) {
			throw new PlaynovaException(
					ErrorCode.CONFLICT,
					"Completed matches cannot be silently reverted. Use versioned correction workflow.",
					HttpStatus.CONFLICT
			);
		}
		match.setStatus(status);
		return toResponse(matchRepository.save(match));
	}

	public MatchResponse submitForApproval(String id) {
		Match match = getEntity(id);
		match.setLegalApprovalStatus(LegalApprovalStatus.LEGAL_REVIEW_PENDING);
		return toResponse(matchRepository.save(match));
	}

	public MatchResponse approve(String id) {
		Match match = getEntity(id);
		match.setLegalApprovalStatus(LegalApprovalStatus.APPROVED);
		return toResponse(matchRepository.save(match));
	}

	public MatchResponse publish(String id) {
		Match match = getEntity(id);
		if (properties.getCompliance().isRequireLegalApprovalBeforePublish()
				&& match.getLegalApprovalStatus() != LegalApprovalStatus.APPROVED) {
			throw new PlaynovaException(
					ErrorCode.LEGAL_APPROVAL_REQUIRED,
					"Match requires legal approval before publish",
					HttpStatus.CONFLICT
			);
		}
		match.setPublished(true);
		return toResponse(matchRepository.save(match));
	}

	public MatchResponse updateScore(String id, Map<String, Object> score, boolean finalize) {
		Match match = getEntity(id);
		if (match.getStatus() == MatchStatus.COMPLETED && match.getResultVersion() > 0) {
			match.setResultVersion(match.getResultVersion() + 1);
		} else if (finalize) {
			match.setResultVersion(Math.max(1, match.getResultVersion()));
			match.setStatus(MatchStatus.COMPLETED);
		}
		Map<String, Object> next = new HashMap<>(match.getScore() == null ? Map.of() : match.getScore());
		next.putAll(score);
		next.put("updatedAt", java.time.Instant.now().toString());
		match.setScore(next);
		return toResponse(matchRepository.save(match));
	}

	public Match getEntity(String id) {
		return matchRepository.findById(id)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Match not found", HttpStatus.NOT_FOUND));
	}

	private void validateCreate(CreateMatchRequest request) {
		sportService.getById(request.getSportId());
		Competition competition = competitionService.get(request.getCompetitionId());
		if (!competition.getSportId().equals(request.getSportId())) {
			throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Competition does not belong to sport", HttpStatus.BAD_REQUEST);
		}
		RealTeam home = teamService.get(request.getHomeTeamId());
		RealTeam away = teamService.get(request.getAwayTeamId());
		if (!home.getSportId().equals(request.getSportId()) || !away.getSportId().equals(request.getSportId())) {
			throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Teams must belong to the selected sport", HttpStatus.BAD_REQUEST);
		}
		if (home.getId().equals(away.getId())) {
			throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Home and away teams must differ", HttpStatus.BAD_REQUEST);
		}
	}

	private Map<String, Object> defaultFantasyConfig(String sportId) {
		Sport sport = sportService.getById(sportId);
		if ("CRICKET".equalsIgnoreCase(sport.getCode())) {
			return Map.of(
					"squadSize", 11,
					"credits", 100,
					"maxFromOneTeam", 7,
					"captainMultiplier", 2.0,
					"viceCaptainMultiplier", 1.5,
					"roles", Map.of(
							"WK", Map.of("min", 1, "max", 4),
							"BAT", Map.of("min", 3, "max", 6),
							"AR", Map.of("min", 1, "max", 4),
							"BOWL", Map.of("min", 3, "max", 6)
					)
			);
		}
		return Map.of(
				"squadSize", 11,
				"credits", 100,
				"formations", List.of("4-3-3", "4-4-2", "3-5-2"),
				"roles", Map.of(
						"GK", Map.of("min", 1, "max", 1),
						"DEF", Map.of("min", 3, "max", 5),
						"MID", Map.of("min", 3, "max", 5),
						"FWD", Map.of("min", 1, "max", 3)
				)
		);
	}

	private MatchStatus parseStatus(String status) {
		if (status == null || status.isBlank()) {
			return null;
		}
		try {
			return MatchStatus.valueOf(status.toUpperCase());
		} catch (IllegalArgumentException ex) {
			throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Invalid match status", HttpStatus.BAD_REQUEST);
		}
	}

	public MatchResponse toResponse(Match match) {
		Sport sport = sportService.getById(match.getSportId());
		Competition competition = competitionService.get(match.getCompetitionId());
		RealTeam home = teamService.get(match.getHomeTeamId());
		RealTeam away = teamService.get(match.getAwayTeamId());
		return new MatchResponse(
				match.getId(),
				match.getSportId(),
				sport.getCode(),
				sport.getName(),
				match.getCompetitionId(),
				competition.getName(),
				home.getId(),
				home.getName(),
				home.getShortName(),
				away.getId(),
				away.getName(),
				away.getShortName(),
				match.getStartTime(),
				match.getVenue(),
				match.getStatus().name(),
				match.getLegalApprovalStatus().name(),
				match.isPublished(),
				match.getDataProvider(),
				match.getExternalMatchId(),
				match.getResultVersion(),
				match.getScore(),
				match.getFantasyConfig(),
				match.getSquadPlayerIds(),
				match.getNotes()
		);
	}
}
