package com.playnova.modules.sports.service;

import com.playnova.integrations.sports.MatchProvider;
import com.playnova.integrations.sports.PlayerProvider;
import com.playnova.integrations.sports.TeamProvider;
import com.playnova.integrations.sports.model.ProviderMatch;
import com.playnova.integrations.sports.model.ProviderPlayer;
import com.playnova.integrations.sports.model.ProviderTeam;
import com.playnova.modules.competitions.model.Competition;
import com.playnova.modules.competitions.repository.CompetitionRepository;
import com.playnova.modules.matches.model.LegalApprovalStatus;
import com.playnova.modules.matches.model.Match;
import com.playnova.modules.matches.model.MatchStatus;
import com.playnova.modules.matches.repository.MatchRepository;
import com.playnova.modules.players.model.Player;
import com.playnova.modules.players.repository.PlayerRepository;
import com.playnova.modules.sports.model.Sport;
import com.playnova.modules.teams.model.RealTeam;
import com.playnova.modules.teams.repository.RealTeamRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SportsDataSyncService {

	private static final Logger log = LoggerFactory.getLogger(SportsDataSyncService.class);

	private final SportService sportService;
	private final TeamProvider teamProvider;
	private final PlayerProvider playerProvider;
	private final MatchProvider matchProvider;
	private final RealTeamRepository teamRepository;
	private final PlayerRepository playerRepository;
	private final CompetitionRepository competitionRepository;
	private final MatchRepository matchRepository;

	public SportsDataSyncService(
			SportService sportService,
			TeamProvider teamProvider,
			PlayerProvider playerProvider,
			MatchProvider matchProvider,
			RealTeamRepository teamRepository,
			PlayerRepository playerRepository,
			CompetitionRepository competitionRepository,
			MatchRepository matchRepository
	) {
		this.sportService = sportService;
		this.teamProvider = teamProvider;
		this.playerProvider = playerProvider;
		this.matchProvider = matchProvider;
		this.teamRepository = teamRepository;
		this.playerRepository = playerRepository;
		this.competitionRepository = competitionRepository;
		this.matchRepository = matchRepository;
	}

	public Map<String, Object> syncSport(String sportCode) {
		Sport sport = sportService.getByCode(sportCode);
		int teamsUpserted = 0;
		int playersUpserted = 0;
		int matchesUpserted = 0;

		for (ProviderTeam providerTeam : teamProvider.fetchTeams(sport.getCode())) {
			RealTeam team = teamRepository.findBySportIdAndShortNameIgnoreCase(sport.getId(), providerTeam.shortName())
					.orElseGet(RealTeam::new);
			boolean isNew = team.getId() == null;
			team.setSportId(sport.getId());
			team.setName(providerTeam.name());
			team.setShortName(providerTeam.shortName().toUpperCase());
			team.setCity(providerTeam.city());
			team.setActive(true);
			team.setExternalTeamId(providerTeam.externalTeamId());
			team.setDataProvider(teamProvider.providerCode());
			teamRepository.save(team);
			if (isNew) {
				teamsUpserted++;
			}

			for (ProviderPlayer providerPlayer : playerProvider.fetchPlayers(sport.getCode(), providerTeam.shortName())) {
				boolean exists = playerRepository.findByRealTeamId(team.getId()).stream()
						.anyMatch(p -> providerPlayer.fullName().equalsIgnoreCase(p.getFullName()));
				if (exists) {
					continue;
				}
				Player player = new Player();
				player.setSportId(sport.getId());
				player.setRealTeamId(team.getId());
				player.setFullName(providerPlayer.fullName());
				player.setRole(providerPlayer.role().toUpperCase());
				player.setCredits(providerPlayer.credits());
				player.setAvailable(true);
				player.setExternalPlayerId(providerPlayer.externalPlayerId());
				player.setDataProvider(playerProvider.providerCode());
				playerRepository.save(player);
				playersUpserted++;
			}
		}

		for (ProviderMatch providerMatch : matchProvider.fetchUpcomingMatches(sport.getCode())) {
			Competition competition = competitionRepository
					.findBySportIdAndCodeIgnoreCase(sport.getId(), providerMatch.competitionCode())
					.orElseGet(() -> {
						Competition created = new Competition();
						created.setSportId(sport.getId());
						created.setCode(providerMatch.competitionCode().toUpperCase());
						created.setName(providerMatch.competitionCode().toUpperCase());
						created.setSeason("2026");
						created.setActive(true);
						created.setDataProvider(matchProvider.providerCode());
						return competitionRepository.save(created);
					});

			RealTeam home = teamRepository.findBySportIdAndShortNameIgnoreCase(sport.getId(), providerMatch.homeTeamShortName())
					.orElseThrow();
			RealTeam away = teamRepository.findBySportIdAndShortNameIgnoreCase(sport.getId(), providerMatch.awayTeamShortName())
					.orElseThrow();

			Match match = matchRepository
					.findByExternalMatchIdAndDataProvider(providerMatch.externalMatchId(), matchProvider.providerCode())
					.orElseGet(Match::new);
			boolean isNew = match.getId() == null;
			match.setSportId(sport.getId());
			match.setCompetitionId(competition.getId());
			match.setHomeTeamId(home.getId());
			match.setAwayTeamId(away.getId());
			match.setStartTime(providerMatch.startTime());
			match.setVenue(providerMatch.venue());
			match.setStatus(MatchStatus.UPCOMING);
			match.setExternalMatchId(providerMatch.externalMatchId());
			match.setDataProvider(matchProvider.providerCode());
			List<String> squad = new ArrayList<>();
			squad.addAll(playerRepository.findByRealTeamId(home.getId()).stream().map(Player::getId).toList());
			squad.addAll(playerRepository.findByRealTeamId(away.getId()).stream().map(Player::getId).toList());
			match.setSquadPlayerIds(squad);
			if (match.getLegalApprovalStatus() == null) {
				match.setLegalApprovalStatus(LegalApprovalStatus.DRAFT);
			}
			if (match.getFantasyConfig() == null || match.getFantasyConfig().isEmpty()) {
				match.setFantasyConfig(new HashMap<>());
			}
			matchRepository.save(match);
			if (isNew) {
				matchesUpserted++;
			}
		}

		Map<String, Object> result = new HashMap<>();
		result.put("provider", teamProvider.providerCode());
		result.put("sport", sport.getCode());
		result.put("teamsUpserted", teamsUpserted);
		result.put("playersUpserted", playersUpserted);
		result.put("matchesUpserted", matchesUpserted);
		result.put("note", "DEV adapter only. Replace with licensed provider before production.");
		log.info("Synced sport {} via {}: teams={}, players={}, matches={}",
				sport.getCode(), teamProvider.providerCode(), teamsUpserted, playersUpserted, matchesUpserted);
		return result;
	}
}
