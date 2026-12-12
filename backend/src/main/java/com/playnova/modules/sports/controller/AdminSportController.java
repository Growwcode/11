package com.playnova.modules.sports.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.competitions.model.Competition;
import com.playnova.modules.competitions.service.CompetitionService;
import com.playnova.modules.players.model.Player;
import com.playnova.modules.players.service.PlayerService;
import com.playnova.modules.sports.model.Sport;
import com.playnova.modules.sports.service.SportService;
import com.playnova.modules.teams.model.RealTeam;
import com.playnova.modules.teams.service.TeamService;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminSportController {

	private final SportService sportService;
	private final CompetitionService competitionService;
	private final TeamService teamService;
	private final PlayerService playerService;

	public AdminSportController(
			SportService sportService,
			CompetitionService competitionService,
			TeamService teamService,
			PlayerService playerService
	) {
		this.sportService = sportService;
		this.competitionService = competitionService;
		this.teamService = teamService;
		this.playerService = playerService;
	}

	@GetMapping("/sports")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<List<Sport>> sports() {
		return ApiResponse.ok(sportService.listAll());
	}

	@PatchMapping("/sports/{id}")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<Sport> updateSport(@PathVariable String id, @RequestBody Map<String, Object> body) {
		return ApiResponse.ok(sportService.update(id, body));
	}

	@GetMapping("/competitions")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<List<Competition>> competitions(@RequestParam(required = false) String sportId) {
		return ApiResponse.ok(competitionService.list(sportId));
	}

	@PostMapping("/competitions")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<Competition> createCompetition(@RequestBody Competition competition) {
		return ApiResponse.ok(competitionService.create(competition));
	}

	@GetMapping("/teams")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<List<RealTeam>> teams(@RequestParam String sportId) {
		return ApiResponse.ok(teamService.listBySport(sportId));
	}

	@PostMapping("/teams")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<RealTeam> createTeam(@RequestBody RealTeam team) {
		return ApiResponse.ok(teamService.create(team));
	}

	@GetMapping("/players")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<Map<String, Object>> players(
			@RequestParam String sportId,
			@RequestParam(required = false) String role,
			@RequestParam(required = false) String q,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "50") int size
	) {
		Page<Player> result = playerService.search(sportId, role, q, page, size);
		return ApiResponse.ok(Map.of(
				"items", result.getContent(),
				"page", result.getNumber(),
				"size", result.getSize(),
				"totalElements", result.getTotalElements(),
				"totalPages", result.getTotalPages()
		));
	}

	@PostMapping("/players")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<Player> createPlayer(@RequestBody Player player) {
		return ApiResponse.ok(playerService.create(player));
	}

	@PatchMapping("/players/{id}")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<Player> updatePlayer(@PathVariable String id, @RequestBody Map<String, Object> body) {
		return ApiResponse.ok(playerService.update(id, body));
	}
}
