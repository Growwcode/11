package com.playnova.modules.matches.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.matches.dto.CreateMatchRequest;
import com.playnova.modules.matches.dto.MatchResponse;
import com.playnova.modules.matches.model.MatchStatus;
import com.playnova.modules.matches.service.MatchService;
import com.playnova.modules.sports.service.SportsDataSyncService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminMatchController {

	private final MatchService matchService;
	private final SportsDataSyncService syncService;

	public AdminMatchController(MatchService matchService, SportsDataSyncService syncService) {
		this.matchService = matchService;
		this.syncService = syncService;
	}

	@GetMapping("/matches")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<Map<String, Object>> list(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size
	) {
		Page<MatchResponse> result = matchService.listAllAdmin(page, size);
		return ApiResponse.ok(Map.of(
				"items", result.getContent(),
				"page", result.getNumber(),
				"size", result.getSize(),
				"totalElements", result.getTotalElements(),
				"totalPages", result.getTotalPages()
		));
	}

	@GetMapping("/matches/{id}")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<MatchResponse> get(@PathVariable String id) {
		return ApiResponse.ok(matchService.getAdmin(id));
	}

	@PostMapping("/matches")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<MatchResponse> create(@Valid @RequestBody CreateMatchRequest request) {
		return ApiResponse.ok("Match created", matchService.create(request));
	}

	@PutMapping("/matches/{id}/status")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<MatchResponse> updateStatus(@PathVariable String id, @RequestBody Map<String, String> body) {
		MatchStatus status = MatchStatus.valueOf(body.get("status").toUpperCase());
		return ApiResponse.ok(matchService.updateStatus(id, status));
	}

	@PostMapping("/matches/{id}/submit-approval")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<MatchResponse> submitApproval(@PathVariable String id) {
		return ApiResponse.ok(matchService.submitForApproval(id));
	}

	@PostMapping("/matches/{id}/approve")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN')")
	public ApiResponse<MatchResponse> approve(@PathVariable String id) {
		return ApiResponse.ok(matchService.approve(id));
	}

	@PostMapping("/matches/{id}/publish")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<MatchResponse> publish(@PathVariable String id) {
		return ApiResponse.ok(matchService.publish(id));
	}

	@PutMapping("/matches/{id}/score")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<MatchResponse> score(
			@PathVariable String id,
			@RequestBody Map<String, Object> score,
			@RequestParam(defaultValue = "false") boolean finalize
	) {
		return ApiResponse.ok(matchService.updateScore(id, score, finalize));
	}

	@PostMapping("/sports/{code}/sync")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER')")
	public ApiResponse<Map<String, Object>> sync(@PathVariable String code) {
		return ApiResponse.ok("Sync completed", syncService.syncSport(code));
	}
}
