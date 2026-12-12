package com.playnova.modules.sports.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.sports.model.Sport;
import com.playnova.modules.sports.service.SportService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sports")
public class SportController {

	private final SportService sportService;

	public SportController(SportService sportService) {
		this.sportService = sportService;
	}

	@GetMapping
	public ApiResponse<List<Sport>> list() {
		return ApiResponse.ok(sportService.listEnabled());
	}

	@GetMapping("/{id}")
	public ApiResponse<Sport> get(@PathVariable String id) {
		return ApiResponse.ok(sportService.getById(id));
	}
}
