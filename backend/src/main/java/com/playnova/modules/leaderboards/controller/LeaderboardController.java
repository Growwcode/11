package com.playnova.modules.leaderboards.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.leaderboards.service.LeaderboardService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/leaderboards")
public class LeaderboardController {

	private final LeaderboardService leaderboardService;

	public LeaderboardController(LeaderboardService leaderboardService) {
		this.leaderboardService = leaderboardService;
	}

	@GetMapping("/fantasy")
	public ApiResponse<List<LeaderboardService.LeaderboardRow>> fantasy(
			@RequestParam(defaultValue = "50") int limit
	) {
		return ApiResponse.ok(leaderboardService.fantasyGlobal(Math.min(limit, 100)));
	}

	@GetMapping("/global")
	public ApiResponse<List<LeaderboardService.LeaderboardRow>> global(
			@RequestParam(defaultValue = "50") int limit
	) {
		return ApiResponse.ok(leaderboardService.fantasyGlobal(Math.min(limit, 100)));
	}
}
