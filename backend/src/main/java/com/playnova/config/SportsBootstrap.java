package com.playnova.config;

import com.playnova.modules.competitions.model.Competition;
import com.playnova.modules.competitions.repository.CompetitionRepository;
import com.playnova.modules.matches.model.LegalApprovalStatus;
import com.playnova.modules.matches.repository.MatchRepository;
import com.playnova.modules.sports.model.Sport;
import com.playnova.modules.sports.repository.SportRepository;
import com.playnova.modules.sports.service.SportsDataSyncService;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
public class SportsBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(SportsBootstrap.class);

	private final SportRepository sportRepository;
	private final CompetitionRepository competitionRepository;
	private final SportsDataSyncService syncService;
	private final MatchRepository matchRepository;

	public SportsBootstrap(
			SportRepository sportRepository,
			CompetitionRepository competitionRepository,
			SportsDataSyncService syncService,
			MatchRepository matchRepository
	) {
		this.sportRepository = sportRepository;
		this.competitionRepository = competitionRepository;
		this.syncService = syncService;
		this.matchRepository = matchRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		Sport cricket = upsertSport(
				"CRICKET",
				"Cricket",
				"Indian cricket competitions",
				List.of("WK", "BAT", "AR", "BOWL"),
				Map.of("defaultCredits", 100, "squadSize", 11, "maxFromOneTeam", 7),
				Map.of("runs", 1, "four", 1, "six", 2, "wicket", 25, "catch", 8)
		);
		Sport football = upsertSport(
				"FOOTBALL",
				"Football",
				"Indian football competitions",
				List.of("GK", "DEF", "MID", "FWD"),
				Map.of("defaultCredits", 100, "squadSize", 11, "formations", List.of("4-3-3", "4-4-2", "3-5-2")),
				Map.of("goal", 40, "assist", 20, "cleanSheet", 20, "yellowCard", -5, "redCard", -10)
		);

		upsertCompetition(cricket.getId(), "IPL", "Indian Premier League", "2026");
		upsertCompetition(football.getId(), "ISL", "Indian Super League", "2025-26");

		if (matchRepository.count() == 0) {
			syncService.syncSport("CRICKET");
			syncService.syncSport("FOOTBALL");
			matchRepository.findAll().forEach(match -> {
				match.setLegalApprovalStatus(LegalApprovalStatus.APPROVED);
				match.setPublished(true);
				matchRepository.save(match);
			});
			log.info("Seeded and published demo matches for cricket and football");
		}
	}

	private Sport upsertSport(
			String code,
			String name,
			String description,
			List<String> roles,
			Map<String, Object> settings,
			Map<String, Object> scoring
	) {
		Sport sport = sportRepository.findByCodeIgnoreCase(code).orElseGet(Sport::new);
		sport.setCode(code);
		sport.setName(name);
		sport.setDescription(description);
		sport.setEnabled(true);
		sport.setPlayerRoles(roles);
		sport.setSettings(settings);
		sport.setScoringCategories(scoring);
		return sportRepository.save(sport);
	}

	private void upsertCompetition(String sportId, String code, String name, String season) {
		Competition competition = competitionRepository.findBySportIdAndCodeIgnoreCase(sportId, code).orElseGet(Competition::new);
		competition.setSportId(sportId);
		competition.setCode(code);
		competition.setName(name);
		competition.setSeason(season);
		competition.setActive(true);
		competition.setCountry("IN");
		competitionRepository.save(competition);
	}
}
