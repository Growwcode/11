package com.playnova.modules.fantasy.service;

import com.playnova.modules.fantasy.dto.FantasyValidationResult;
import com.playnova.modules.matches.model.Match;
import com.playnova.modules.players.model.Player;
import com.playnova.modules.scoring.model.ScoringRule;
import com.playnova.modules.scoring.repository.ScoringRuleRepository;
import com.playnova.modules.sports.model.Sport;
import com.playnova.modules.sports.service.SportService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class FantasyValidationService {

	private final ScoringRuleRepository scoringRuleRepository;
	private final SportService sportService;

	public FantasyValidationService(ScoringRuleRepository scoringRuleRepository, SportService sportService) {
		this.scoringRuleRepository = scoringRuleRepository;
		this.sportService = sportService;
	}

	public FantasyValidationResult validate(
			Match match,
			List<Player> selected,
			String captainId,
			String viceCaptainId
	) {
		Sport sport = sportService.getById(match.getSportId());
		ScoringRule rules = scoringRuleRepository.findBySportCodeAndActiveTrue(sport.getCode())
				.orElseGet(() -> defaultRules(sport.getCode()));

		@SuppressWarnings("unchecked")
		Map<String, Object> teamRules = rules.getTeamRules() == null ? Map.of() : rules.getTeamRules();
		int squadSize = ((Number) teamRules.getOrDefault("squadSize", 11)).intValue();
		double budget = ((Number) teamRules.getOrDefault("credits", 100)).doubleValue();
		int maxFromOneTeam = ((Number) teamRules.getOrDefault("maxFromOneTeam", 7)).intValue();

		List<String> errors = new ArrayList<>();
		double totalCredits = selected.stream().mapToDouble(Player::getCredits).sum();

		if (selected.size() != squadSize) {
			errors.add("Select exactly " + squadSize + " players");
		}

		Set<String> ids = selected.stream().map(Player::getId).collect(Collectors.toSet());
		if (ids.size() != selected.size()) {
			errors.add("Duplicate players are not allowed");
		}

		Set<String> squad = new HashSet<>(match.getSquadPlayerIds() == null ? List.of() : match.getSquadPlayerIds());
		for (Player player : selected) {
			if (!squad.isEmpty() && !squad.contains(player.getId())) {
				errors.add(player.getFullName() + " is not in the match squad");
			}
			if (!player.isAvailable()) {
				errors.add(player.getFullName() + " is unavailable");
			}
		}

		if (totalCredits > budget + 0.0001) {
			errors.add("Credits exceeded. Used " + totalCredits + " of " + budget);
		}

		if (captainId == null || !ids.contains(captainId)) {
			errors.add("Captain must be one of the selected players");
		}
		if (viceCaptainId == null || !ids.contains(viceCaptainId)) {
			errors.add("Vice-captain must be one of the selected players");
		}
		if (captainId != null && captainId.equals(viceCaptainId)) {
			errors.add("Captain and vice-captain must be different");
		}

		Map<String, Long> byTeam = selected.stream()
				.collect(Collectors.groupingBy(Player::getRealTeamId, Collectors.counting()));
		byTeam.forEach((teamId, count) -> {
			if (count > maxFromOneTeam) {
				errors.add("Maximum " + maxFromOneTeam + " players allowed from one real-world team");
			}
		});

		@SuppressWarnings("unchecked")
		Map<String, Object> roleLimits = (Map<String, Object>) teamRules.getOrDefault("roles", Map.of());
		Map<String, Long> byRole = selected.stream()
				.collect(Collectors.groupingBy(p -> p.getRole().toUpperCase(), Collectors.counting()));
		roleLimits.forEach((role, limitObj) -> {
			@SuppressWarnings("unchecked")
			Map<String, Object> limit = (Map<String, Object>) limitObj;
			long count = byRole.getOrDefault(role.toUpperCase(), 0L);
			int min = ((Number) limit.getOrDefault("min", 0)).intValue();
			int max = ((Number) limit.getOrDefault("max", squadSize)).intValue();
			if (count < min || count > max) {
				errors.add(role + " count must be between " + min + " and " + max + " (current " + count + ")");
			}
		});

		if (!errors.isEmpty()) {
			return FantasyValidationResult.fail(errors.stream().distinct().toList(), totalCredits, budget);
		}
		return FantasyValidationResult.ok(totalCredits, budget);
	}

	public ScoringRule defaultRules(String sportCode) {
		ScoringRule rule = new ScoringRule();
		rule.setSportCode(sportCode);
		rule.setVersion("v1");
		rule.setActive(true);
		Map<String, Object> teamRules = new HashMap<>();
		teamRules.put("squadSize", 11);
		teamRules.put("credits", 100);
		teamRules.put("maxFromOneTeam", 7);
		teamRules.put("captainMultiplier", 2.0);
		teamRules.put("viceCaptainMultiplier", 1.5);
		if ("CRICKET".equalsIgnoreCase(sportCode)) {
			teamRules.put("roles", Map.of(
					"WK", Map.of("min", 1, "max", 4),
					"BAT", Map.of("min", 3, "max", 6),
					"AR", Map.of("min", 1, "max", 4),
					"BOWL", Map.of("min", 3, "max", 6)
			));
			rule.setEventPoints(Map.of(
					"RUN", 1.0,
					"FOUR", 1.0,
					"SIX", 2.0,
					"WICKET", 25.0,
					"CATCH", 8.0,
					"STUMPING", 12.0,
					"RUN_OUT", 6.0,
					"MAIDEN", 12.0
			));
		} else {
			teamRules.put("roles", Map.of(
					"GK", Map.of("min", 1, "max", 1),
					"DEF", Map.of("min", 3, "max", 5),
					"MID", Map.of("min", 3, "max", 5),
					"FWD", Map.of("min", 1, "max", 3)
			));
			rule.setEventPoints(Map.of(
					"GOAL", 40.0,
					"ASSIST", 20.0,
					"CLEAN_SHEET", 20.0,
					"SAVE", 2.0,
					"YELLOW_CARD", -5.0,
					"RED_CARD", -10.0,
					"OWN_GOAL", -5.0
			));
		}
		rule.setTeamRules(teamRules);
		return rule;
	}
}
