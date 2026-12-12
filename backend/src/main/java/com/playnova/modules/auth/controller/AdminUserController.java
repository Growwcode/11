package com.playnova.modules.auth.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.auth.model.AdminUser;
import com.playnova.modules.auth.repository.AdminUserRepository;
import com.playnova.modules.users.model.User;
import com.playnova.modules.users.repository.UserRepository;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminUserController {

	private final UserRepository userRepository;
	private final AdminUserRepository adminUserRepository;

	public AdminUserController(UserRepository userRepository, AdminUserRepository adminUserRepository) {
		this.userRepository = userRepository;
		this.adminUserRepository = adminUserRepository;
	}

	@GetMapping("/users")
	@PreAuthorize("hasAnyRole('SUPER_ADMIN','SUPPORT_EXECUTIVE')")
	public ApiResponse<Map<String, Object>> listUsers(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size
	) {
		var result = userRepository.findAll(PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt")));
		List<Map<String, Object>> items = result.getContent().stream().map(this::mapUser).toList();
		return ApiResponse.ok(Map.of(
				"items", items,
				"page", result.getNumber(),
				"size", result.getSize(),
				"totalElements", result.getTotalElements(),
				"totalPages", result.getTotalPages()
		));
	}

	@GetMapping("/admins")
	@PreAuthorize("hasRole('SUPER_ADMIN')")
	public ApiResponse<List<Map<String, Object>>> listAdmins() {
		List<Map<String, Object>> items = adminUserRepository.findAll().stream().map(this::mapAdmin).toList();
		return ApiResponse.ok(items);
	}

	private Map<String, Object> mapUser(User user) {
		return Map.of(
				"id", user.getId(),
				"fullName", user.getFullName() == null ? "" : user.getFullName(),
				"mobile", user.getMobile(),
				"email", user.getEmail() == null ? "" : user.getEmail(),
				"status", user.getStatus().name(),
				"createdAt", user.getCreatedAt() == null ? "" : user.getCreatedAt().toString()
		);
	}

	private Map<String, Object> mapAdmin(AdminUser admin) {
		return Map.of(
				"id", admin.getId(),
				"fullName", admin.getFullName(),
				"email", admin.getEmail(),
				"roles", admin.getRoles(),
				"active", admin.isActive()
		);
	}
}
