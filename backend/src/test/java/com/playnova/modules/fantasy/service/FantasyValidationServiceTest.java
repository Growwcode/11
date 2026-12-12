package com.playnova.modules.fantasy.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.playnova.modules.fantasy.dto.FantasyValidationResult;
import com.playnova.modules.matches.model.Match;
import com.playnova.modules.players.model.Player;
import com.playnova.modules.scoring.repository.ScoringRuleRepository;
import com.playnova.modules.sports.model.Sport;
import com.playnova.modules.sports.service.SportService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FantasyValidationServiceTest {

	@Test
	void rejectsOverBudgetAndInvalidCaptain() {
		ScoringRuleRepository ruleRepo = mock(ScoringRuleRepository.class);
		SportService sportService = mock(SportService.class);
		FantasyValidationService service = new FantasyValidationService(ruleRepo, sportService);

		Sport sport = new Sport();
		sport.setId("s1");
		sport.setCode("CRICKET");
		when(sportService.getById("s1")).thenReturn(sport);
		when(ruleRepo.findBySportCodeAndActiveTrue("CRICKET")).thenReturn(Optional.of(service.defaultRules("CRICKET")));

		Match match = new Match();
		match.setSportId("s1");
		match.setSquadPlayerIds(new ArrayList<>());

		List<Player> players = new ArrayList<>();
		for (int i = 0; i < 11; i++) {
			Player p = new Player();
			p.setId("p" + i);
			p.setRole(i == 0 ? "WK" : i < 4 ? "BAT" : i < 6 ? "AR" : "BOWL");
			p.setCredits(20);
			p.setRealTeamId(i < 8 ? "t1" : "t2");
			p.setAvailable(true);
			p.setFullName("P" + i);
			players.add(p);
			match.getSquadPlayerIds().add(p.getId());
		}

		FantasyValidationResult result = service.validate(match, players, "missing", "p1");
		assertFalse(result.isValid());
		assertTrue(result.getErrors().stream().anyMatch(e -> e.toLowerCase().contains("credit") || e.toLowerCase().contains("captain")));
	}
}
