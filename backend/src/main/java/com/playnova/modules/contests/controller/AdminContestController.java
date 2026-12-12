package com.playnova.modules.contests.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.contests.dto.CreateContestRequest;
import com.playnova.modules.contests.model.Contest;
import com.playnova.modules.contests.service.ContestService;
import com.playnova.modules.scoring.model.ScoreEvent;
import com.playnova.modules.scoring.service.FantasyScoringService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminContestController {

	private final ContestService contestService;
	private final FantasyScoringService scoringService;

	public AdminContestController(ContestService contestService, FantasyScoringService scoringService) {
		this.contestService = contestService;
		this.scoringService = scoringService;
	}

	@GetMapping("/contests")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTEST_MANAGER')")
	public ApiResponse<List<Contest>> list() {
		return ApiResponse.ok(contestService.listAllAdmin());
	}

	@PostMapping("/contests")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTEST_MANAGER')")
	public ApiResponse<Contest> create(@Valid @RequestBody CreateContestRequest request) {
		return ApiResponse.ok("Contest created", contestService.create(request));
	}

	@PostMapping("/contests/{id}/approve")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN')")
	public ApiResponse<Contest> approve(@PathVariable String id) {
		return ApiResponse.ok(contestService.approve(id));
	}

	@PostMapping("/contests/{id}/publish")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTEST_MANAGER')")
	public ApiResponse<Contest> publish(@PathVariable String id) {
		return ApiResponse.ok(contestService.publish(id));
	}

	@PostMapping("/contests/{id}/pause")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTEST_MANAGER')")
	public ApiResponse<Contest> pause(@PathVariable String id) {
		return ApiResponse.ok(contestService.pause(id));
	}

	@PostMapping("/contests/{id}/cancel")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTEST_MANAGER')")
	public ApiResponse<Contest> cancel(@PathVariable String id) {
		return ApiResponse.ok(contestService.cancel(id));
	}

	@PostMapping("/matches/{matchId}/score-events")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SPORTS_MANAGER','CONTEST_MANAGER')")
	public ApiResponse<ScoreEvent> scoreEvent(@PathVariable String matchId, @RequestBody Map<String, String> body) {
		String idempotencyKey = body.getOrDefault("idempotencyKey", UUID.randomUUID().toString());
		return ApiResponse.ok(scoringService.recordEvent(
				matchId,
				body.get("playerId"),
				body.get("eventType"),
				idempotencyKey
		));
	}

	@PostMapping("/matches/{matchId}/recalculate-fantasy")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTEST_MANAGER')")
	public ApiResponse<Map<String, Object>> recalculate(@PathVariable String matchId) {
		return ApiResponse.ok(scoringService.recalculateMatch(matchId));
	}
}
