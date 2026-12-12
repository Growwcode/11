package com.playnova.modules.players.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.players.model.Player;
import com.playnova.modules.players.service.PlayerService;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/players")
public class PlayerController {

	private final PlayerService playerService;

	public PlayerController(PlayerService playerService) {
		this.playerService = playerService;
	}

	@GetMapping
	public ApiResponse<Map<String, Object>> list(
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
}
