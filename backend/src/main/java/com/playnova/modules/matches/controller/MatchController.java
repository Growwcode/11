package com.playnova.modules.matches.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.matches.dto.MatchResponse;
import com.playnova.modules.matches.service.MatchService;
import com.playnova.modules.players.model.Player;
import com.playnova.modules.players.service.PlayerService;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/matches")
public class MatchController {

	private final MatchService matchService;
	private final PlayerService playerService;

	public MatchController(MatchService matchService, PlayerService playerService) {
		this.matchService = matchService;
		this.playerService = playerService;
	}

	@GetMapping
	public ApiResponse<Map<String, Object>> list(
			@RequestParam(required = false) String sportId,
			@RequestParam(required = false) String status,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size
	) {
		Page<MatchResponse> result = matchService.listPublished(sportId, status, page, size);
		return ApiResponse.ok(Map.of(
				"items", result.getContent(),
				"page", result.getNumber(),
				"size", result.getSize(),
				"totalElements", result.getTotalElements(),
				"totalPages", result.getTotalPages()
		));
	}

	@GetMapping("/featured")
	public ApiResponse<List<MatchResponse>> featured() {
		return ApiResponse.ok(matchService.featured());
	}

	@GetMapping("/{id}")
	public ApiResponse<MatchResponse> get(@PathVariable String id) {
		return ApiResponse.ok(matchService.getPublished(id));
	}

	@GetMapping("/{id}/players")
	public ApiResponse<List<Player>> players(@PathVariable String id) {
		MatchResponse match = matchService.getPublished(id);
		return ApiResponse.ok(playerService.findByIds(match.squadPlayerIds()));
	}

	@GetMapping("/{id}/score")
	public ApiResponse<Map<String, Object>> score(@PathVariable String id) {
		MatchResponse match = matchService.getPublished(id);
		return ApiResponse.ok(match.score() == null ? Map.of() : match.score());
	}
}
