package com.playnova.modules.users.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.users.dto.UpdateProfileRequest;
import com.playnova.modules.users.dto.UserProfileResponse;
import com.playnova.modules.users.service.UserService;
import com.playnova.security.SecurityUtils;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	public ApiResponse<UserProfileResponse> me() {
		return ApiResponse.ok(userService.getMe(SecurityUtils.requirePrincipal()));
	}

	@PatchMapping("/me")
	public ApiResponse<UserProfileResponse> updateMe(@Valid @RequestBody UpdateProfileRequest request) {
		return ApiResponse.ok("Profile updated", userService.updateMe(SecurityUtils.requirePrincipal(), request));
	}

	@GetMapping("/me/activity")
	public ApiResponse<List<Map<String, Object>>> activity() {
		return ApiResponse.ok(userService.activity(SecurityUtils.requirePrincipal()));
	}

	@GetMapping("/me/points")
	public ApiResponse<Map<String, Object>> points() {
		return ApiResponse.ok(userService.points(SecurityUtils.requirePrincipal()));
	}

	@GetMapping("/me/achievements")
	public ApiResponse<List<Map<String, Object>>> achievements() {
		return ApiResponse.ok(userService.achievements(SecurityUtils.requirePrincipal()));
	}
}
