package com.playnova.modules.fantasy.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.fantasy.dto.FantasyValidationResult;
import com.playnova.modules.fantasy.dto.SaveFantasyTeamRequest;
import com.playnova.modules.fantasy.model.FantasyTeam;
import com.playnova.modules.fantasy.service.FantasyTeamService;
import com.playnova.security.SecurityUtils;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/fantasy/teams")
public class FantasyController {

	private final FantasyTeamService fantasyTeamService;

	public FantasyController(FantasyTeamService fantasyTeamService) {
		this.fantasyTeamService = fantasyTeamService;
	}

	@PostMapping
	public ApiResponse<FantasyTeam> create(@Valid @RequestBody SaveFantasyTeamRequest request) {
		String userId = SecurityUtils.requirePrincipal().getId();
		return ApiResponse.ok("Fantasy team saved", fantasyTeamService.save(userId, request));
	}

	@PutMapping("/{id}")
	public ApiResponse<FantasyTeam> update(@PathVariable String id, @Valid @RequestBody SaveFantasyTeamRequest request) {
		String userId = SecurityUtils.requirePrincipal().getId();
		fantasyTeamService.getOwned(userId, id);
		return ApiResponse.ok("Fantasy team updated", fantasyTeamService.save(userId, request));
	}

	@GetMapping
	public ApiResponse<List<FantasyTeam>> mine() {
		return ApiResponse.ok(fantasyTeamService.myTeams(SecurityUtils.requirePrincipal().getId()));
	}

	@GetMapping("/{id}")
	public ApiResponse<FantasyTeam> get(@PathVariable String id) {
		return ApiResponse.ok(fantasyTeamService.getOwned(SecurityUtils.requirePrincipal().getId(), id));
	}

	@PostMapping("/validate")
	public ApiResponse<FantasyValidationResult> validateBody(@Valid @RequestBody SaveFantasyTeamRequest request) {
		return ApiResponse.ok(fantasyTeamService.validateOnly(SecurityUtils.requirePrincipal().getId(), request));
	}

	@PostMapping("/{id}/validate")
	public ApiResponse<FantasyValidationResult> validate(@PathVariable String id, @Valid @RequestBody SaveFantasyTeamRequest request) {
		return ApiResponse.ok(fantasyTeamService.validateOnly(SecurityUtils.requirePrincipal().getId(), request));
	}

	@PostMapping("/{id}/lock")
	public ApiResponse<FantasyTeam> lock(@PathVariable String id) {
		return ApiResponse.ok("Team locked", fantasyTeamService.lock(SecurityUtils.requirePrincipal().getId(), id));
	}
}
