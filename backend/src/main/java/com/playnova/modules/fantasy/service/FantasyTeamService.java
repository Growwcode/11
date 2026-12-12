package com.playnova.modules.fantasy.service;

import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.fantasy.dto.FantasyValidationResult;
import com.playnova.modules.fantasy.dto.SaveFantasyTeamRequest;
import com.playnova.modules.fantasy.model.FantasyTeam;
import com.playnova.modules.fantasy.repository.FantasyTeamRepository;
import com.playnova.modules.matches.model.Match;
import com.playnova.modules.matches.model.MatchStatus;
import com.playnova.modules.matches.service.MatchService;
import com.playnova.modules.players.model.Player;
import com.playnova.modules.players.service.PlayerService;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class FantasyTeamService {

	private final FantasyTeamRepository fantasyTeamRepository;
	private final MatchService matchService;
	private final PlayerService playerService;
	private final FantasyValidationService validationService;

	public FantasyTeamService(
			FantasyTeamRepository fantasyTeamRepository,
			MatchService matchService,
			PlayerService playerService,
			FantasyValidationService validationService
	) {
		this.fantasyTeamRepository = fantasyTeamRepository;
		this.matchService = matchService;
		this.playerService = playerService;
		this.validationService = validationService;
	}

	public FantasyTeam save(String userId, SaveFantasyTeamRequest request) {
		Match match = matchService.getEntity(request.getMatchId());
		ensureEditable(match, null);

		List<Player> selected = playerService.findByIds(request.getSelectedPlayers());
		if (selected.size() != request.getSelectedPlayers().size()) {
			throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "One or more players were not found", HttpStatus.BAD_REQUEST);
		}

		FantasyValidationResult validation = validationService.validate(
				match, selected, request.getCaptainId(), request.getViceCaptainId()
		);
		if (!validation.isValid()) {
			throw new PlaynovaException(
					ErrorCode.VALIDATION_ERROR,
					String.join("; ", validation.getErrors()),
					HttpStatus.BAD_REQUEST
			);
		}

		FantasyTeam team = fantasyTeamRepository.findByUserIdAndMatchIdAndSoftDeletedFalse(userId, match.getId())
				.orElseGet(FantasyTeam::new);
		if (team.isLocked()) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Team is locked and cannot be edited", HttpStatus.CONFLICT);
		}

		team.setUserId(userId);
		team.setMatchId(match.getId());
		team.setSportId(match.getSportId());
		team.setSelectedPlayers(request.getSelectedPlayers());
		team.setCaptainId(request.getCaptainId());
		team.setViceCaptainId(request.getViceCaptainId());
		team.setTotalCredits(validation.getTotalCredits());
		team.setValidationStatus("VALID");
		team.setScoringVersion("v1");
		return fantasyTeamRepository.save(team);
	}

	public FantasyValidationResult validateOnly(String userId, SaveFantasyTeamRequest request) {
		Match match = matchService.getEntity(request.getMatchId());
		List<Player> selected = playerService.findByIds(request.getSelectedPlayers());
		return validationService.validate(match, selected, request.getCaptainId(), request.getViceCaptainId());
	}

	public FantasyTeam lock(String userId, String teamId) {
		FantasyTeam team = getOwned(userId, teamId);
		Match match = matchService.getEntity(team.getMatchId());
		if (team.isLocked()) {
			return team;
		}
		if (Instant.now().isAfter(match.getStartTime())) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Match deadline has passed", HttpStatus.CONFLICT);
		}
		if (!"VALID".equals(team.getValidationStatus())) {
			throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Team must be valid before lock", HttpStatus.BAD_REQUEST);
		}
		team.setLockedAt(Instant.now());
		team.setValidationStatus("LOCKED");
		return fantasyTeamRepository.save(team);
	}

	public List<FantasyTeam> myTeams(String userId) {
		return fantasyTeamRepository.findByUserIdAndSoftDeletedFalse(userId);
	}

	public FantasyTeam getOwned(String userId, String teamId) {
		return fantasyTeamRepository.findByIdAndUserIdAndSoftDeletedFalse(teamId, userId)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Fantasy team not found", HttpStatus.NOT_FOUND));
	}

	public FantasyTeam getByUserAndMatch(String userId, String matchId) {
		return fantasyTeamRepository.findByUserIdAndMatchIdAndSoftDeletedFalse(userId, matchId)
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Fantasy team not found for match", HttpStatus.NOT_FOUND));
	}

	private void ensureEditable(Match match, FantasyTeam existing) {
		if (!match.isPublished()) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Match is not published", HttpStatus.CONFLICT);
		}
		if (match.getStatus() != MatchStatus.UPCOMING) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Teams can only be edited for upcoming matches", HttpStatus.CONFLICT);
		}
		if (Instant.now().isAfter(match.getStartTime())) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Entry deadline has passed", HttpStatus.CONFLICT);
		}
		if (existing != null && existing.isLocked()) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Locked teams cannot be edited", HttpStatus.CONFLICT);
		}
	}
}
