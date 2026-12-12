package com.playnova.modules.contests.service;

import com.playnova.config.PlaynovaProperties;
import com.playnova.exception.ErrorCode;
import com.playnova.exception.PlaynovaException;
import com.playnova.modules.contests.dto.CreateContestRequest;
import com.playnova.modules.contests.model.Contest;
import com.playnova.modules.contests.model.ContestEntry;
import com.playnova.modules.contests.model.ContestStatus;
import com.playnova.modules.contests.model.ContestType;
import com.playnova.modules.contests.repository.ContestEntryRepository;
import com.playnova.modules.contests.repository.ContestRepository;
import com.playnova.modules.fantasy.model.FantasyTeam;
import com.playnova.modules.fantasy.service.FantasyTeamService;
import com.playnova.modules.leaderboards.service.LeaderboardService;
import com.playnova.modules.matches.model.LegalApprovalStatus;
import com.playnova.modules.matches.model.Match;
import com.playnova.modules.matches.service.MatchService;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ContestService {

	private final ContestRepository contestRepository;
	private final ContestEntryRepository entryRepository;
	private final MatchService matchService;
	private final FantasyTeamService fantasyTeamService;
	private final LeaderboardService leaderboardService;
	private final PlaynovaProperties properties;

	public ContestService(
			ContestRepository contestRepository,
			ContestEntryRepository entryRepository,
			MatchService matchService,
			FantasyTeamService fantasyTeamService,
			LeaderboardService leaderboardService,
			PlaynovaProperties properties
	) {
		this.contestRepository = contestRepository;
		this.entryRepository = entryRepository;
		this.matchService = matchService;
		this.fantasyTeamService = fantasyTeamService;
		this.leaderboardService = leaderboardService;
		this.properties = properties;
	}

	public Contest create(CreateContestRequest request) {
		Match match = matchService.getEntity(request.getMatchId());
		if (request.getType() == ContestType.HEAD_TO_HEAD) {
			throw new PlaynovaException(
					ErrorCode.COMPLIANCE_VIOLATION,
					"Head-to-Head contests remain disabled until legal approval",
					HttpStatus.CONFLICT
			);
		}

		Contest contest = new Contest();
		contest.setMatchId(match.getId());
		contest.setName(request.getName());
		contest.setType(request.getType());
		contest.setParticipantLimit(request.getParticipantLimit());
		contest.setDeadline(request.getDeadline() != null ? request.getDeadline() : match.getStartTime());
		contest.setStartTime(match.getStartTime());
		contest.setRules(request.getRules());
		contest.setRewardDescription(request.getRewardDescription());
		contest.setSponsorId(request.getSponsorId());
		contest.setCampaignId(request.getCampaignId());
		contest.setEntryFee(0);
		contest.setStatus(ContestStatus.DRAFT);
		contest.setLegalApprovalStatus(LegalApprovalStatus.DRAFT);
		return contestRepository.save(contest);
	}

	public Contest approve(String id) {
		Contest contest = get(id);
		contest.setLegalApprovalStatus(LegalApprovalStatus.APPROVED);
		if (contest.getStatus() == ContestStatus.DRAFT) {
			contest.setStatus(ContestStatus.PENDING_APPROVAL);
		}
		return contestRepository.save(contest);
	}

	public Contest publish(String id) {
		Contest contest = get(id);
		if (contest.getEntryFee() != 0) {
			throw new PlaynovaException(ErrorCode.COMPLIANCE_VIOLATION, "Entry fee must be zero", HttpStatus.CONFLICT);
		}
		if (properties.getCompliance().isRequireLegalApprovalBeforePublish()
				&& contest.getLegalApprovalStatus() != LegalApprovalStatus.APPROVED) {
			throw new PlaynovaException(ErrorCode.LEGAL_APPROVAL_REQUIRED, "Contest requires legal approval", HttpStatus.CONFLICT);
		}
		contest.setStatus(ContestStatus.PUBLISHED);
		return contestRepository.save(contest);
	}

	public Contest pause(String id) {
		Contest contest = get(id);
		contest.setStatus(ContestStatus.PAUSED);
		return contestRepository.save(contest);
	}

	public Contest cancel(String id) {
		Contest contest = get(id);
		contest.setStatus(ContestStatus.CANCELLED);
		return contestRepository.save(contest);
	}

	public ContestEntry join(String userId, String contestId, String fantasyTeamId) {
		Contest contest = get(contestId);
		if (contest.getStatus() != ContestStatus.PUBLISHED) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Contest is not open for joining", HttpStatus.CONFLICT);
		}
		if (contest.getEntryFee() != 0) {
			throw new PlaynovaException(ErrorCode.COMPLIANCE_VIOLATION, "Paid entry is not allowed", HttpStatus.CONFLICT);
		}
		if (contest.getDeadline() != null && Instant.now().isAfter(contest.getDeadline())) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Contest deadline has passed", HttpStatus.CONFLICT);
		}
		if (contest.getParticipantCount() >= contest.getParticipantLimit()) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Contest is full", HttpStatus.CONFLICT);
		}
		if (entryRepository.findByContestIdAndUserId(contestId, userId).isPresent()) {
			throw new PlaynovaException(ErrorCode.CONFLICT, "Already joined this contest", HttpStatus.CONFLICT);
		}

		FantasyTeam team = fantasyTeamService.getOwned(userId, fantasyTeamId);
		if (!team.getMatchId().equals(contest.getMatchId())) {
			throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Team does not belong to this contest match", HttpStatus.BAD_REQUEST);
		}
		if (!"VALID".equals(team.getValidationStatus()) && !"LOCKED".equals(team.getValidationStatus())) {
			throw new PlaynovaException(ErrorCode.VALIDATION_ERROR, "Fantasy team is not valid", HttpStatus.BAD_REQUEST);
		}

		ContestEntry entry = new ContestEntry();
		entry.setContestId(contestId);
		entry.setUserId(userId);
		entry.setFantasyTeamId(team.getId());
		entry.setMatchId(contest.getMatchId());
		entry.setJoinedAt(Instant.now());
		entry.setPoints(0);
		ContestEntry saved = entryRepository.save(entry);

		contest.setParticipantCount((int) entryRepository.countByContestId(contestId));
		contestRepository.save(contest);
		leaderboardService.upsertContestScore(contestId, userId, 0);
		return saved;
	}

	public List<Contest> listPublished(String matchId) {
		if (matchId == null || matchId.isBlank()) {
			return contestRepository.findByStatusAndSoftDeletedFalse(ContestStatus.PUBLISHED);
		}
		return contestRepository.findByMatchIdAndStatusAndSoftDeletedFalse(matchId, ContestStatus.PUBLISHED);
	}

	public List<Contest> listAllAdmin() {
		return contestRepository.findBySoftDeletedFalse();
	}

	public Contest get(String id) {
		return contestRepository.findById(id)
				.filter(c -> !c.isSoftDeleted())
				.orElseThrow(() -> new PlaynovaException(ErrorCode.NOT_FOUND, "Contest not found", HttpStatus.NOT_FOUND));
	}

	public List<ContestEntry> myEntries(String userId, String contestId) {
		return entryRepository.findByContestIdAndUserId(contestId, userId).stream().toList();
	}

	public List<ContestEntry> leaderboard(String contestId) {
		get(contestId);
		return entryRepository.findByContestIdOrderByPointsDesc(contestId);
	}
}
