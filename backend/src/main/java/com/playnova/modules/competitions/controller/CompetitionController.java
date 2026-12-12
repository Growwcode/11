package com.playnova.modules.competitions.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.competitions.model.Competition;
import com.playnova.modules.competitions.service.CompetitionService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/competitions")
public class CompetitionController {

	private final CompetitionService competitionService;

	public CompetitionController(CompetitionService competitionService) {
		this.competitionService = competitionService;
	}

	@GetMapping
	public ApiResponse<List<Competition>> list(@RequestParam(required = false) String sportId) {
		return ApiResponse.ok(competitionService.list(sportId));
	}
}
