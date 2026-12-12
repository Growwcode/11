package com.playnova.modules.teams.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.teams.model.RealTeam;
import com.playnova.modules.teams.service.TeamService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/teams")
public class TeamController {

	private final TeamService teamService;

	public TeamController(TeamService teamService) {
		this.teamService = teamService;
	}

	@GetMapping
	public ApiResponse<List<RealTeam>> list(@RequestParam String sportId) {
		return ApiResponse.ok(teamService.listBySport(sportId));
	}
}
