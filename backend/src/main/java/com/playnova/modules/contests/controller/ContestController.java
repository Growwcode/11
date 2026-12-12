package com.playnova.modules.contests.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.contests.model.Contest;
import com.playnova.modules.contests.model.ContestEntry;
import com.playnova.modules.contests.service.ContestService;
import com.playnova.modules.leaderboards.service.LeaderboardService;
import com.playnova.security.SecurityUtils;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/contests")
public class ContestController {

	private final ContestService contestService;
	private final LeaderboardService leaderboardService;

	public ContestController(ContestService contestService, LeaderboardService leaderboardService) {
		this.contestService = contestService;
		this.leaderboardService = leaderboardService;
	}

	@GetMapping
	public ApiResponse<List<Contest>> list(@RequestParam(required = false) String matchId) {
		return ApiResponse.ok(contestService.listPublished(matchId));
	}

	@GetMapping("/{id}")
	public ApiResponse<Contest> get(@PathVariable String id) {
		return ApiResponse.ok(contestService.get(id));
	}

	@PostMapping("/{id}/join")
	public ApiResponse<ContestEntry> join(@PathVariable String id, @RequestBody Map<String, String> body) {
		String userId = SecurityUtils.requirePrincipal().getId();
		String fantasyTeamId = body.get("fantasyTeamId");
		return ApiResponse.ok("Joined free contest", contestService.join(userId, id, fantasyTeamId));
	}

	@GetMapping("/{id}/leaderboard")
	public ApiResponse<List<LeaderboardService.LeaderboardRow>> leaderboard(@PathVariable String id) {
		contestService.get(id);
		return ApiResponse.ok(leaderboardService.contestLeaderboard(id, 50));
	}

	@GetMapping("/{id}/my-entries")
	public ApiResponse<List<ContestEntry>> myEntries(@PathVariable String id) {
		return ApiResponse.ok(contestService.myEntries(SecurityUtils.requirePrincipal().getId(), id));
	}
}
