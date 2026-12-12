package com.playnova.modules.auth.controller;

import com.playnova.common.ApiResponse;
import com.playnova.modules.auth.dto.AdminLoginRequest;
import com.playnova.modules.auth.dto.AuthResponse;
import com.playnova.modules.auth.dto.SendOtpRequest;
import com.playnova.modules.auth.dto.VerifyOtpRequest;
import com.playnova.modules.auth.service.AdminAuthService;
import com.playnova.modules.auth.service.AuthService;
import com.playnova.modules.auth.service.CookieService;
import com.playnova.security.AuthPrincipal;
import com.playnova.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private final AuthService authService;
	private final AdminAuthService adminAuthService;
	private final CookieService cookieService;

	public AuthController(AuthService authService, AdminAuthService adminAuthService, CookieService cookieService) {
		this.authService = authService;
		this.adminAuthService = adminAuthService;
		this.cookieService = cookieService;
	}

	@PostMapping("/send-otp")
	public ApiResponse<Map<String, Object>> sendOtp(@Valid @RequestBody SendOtpRequest request, HttpServletRequest httpRequest) {
		authService.sendOtp(request, clientIp(httpRequest));
		return ApiResponse.ok("OTP sent successfully", Map.of(
				"mobile", request.getMobile(),
				"purpose", request.getPurpose().toUpperCase(),
				"expiresInSeconds", 300
		));
	}

	@PostMapping("/verify-otp")
	public ApiResponse<AuthResponse> verifyOtp(
			@Valid @RequestBody VerifyOtpRequest request,
			HttpServletRequest httpRequest,
			HttpServletResponse httpResponse
	) {
		AuthService.TokenPair pair = authService.verifyOtp(request, clientIp(httpRequest), httpRequest.getHeader("User-Agent"));
		cookieService.writeRefreshCookie(httpResponse, pair.refreshToken());
		return ApiResponse.ok("Authentication successful", pair.authResponse());
	}

	@PostMapping("/admin/login")
	public ApiResponse<AuthResponse> adminLogin(
			@Valid @RequestBody AdminLoginRequest request,
			HttpServletRequest httpRequest,
			HttpServletResponse httpResponse
	) {
		AuthService.TokenPair pair = adminAuthService.login(request, clientIp(httpRequest), httpRequest.getHeader("User-Agent"));
		cookieService.writeRefreshCookie(httpResponse, pair.refreshToken());
		return ApiResponse.ok("Admin authentication successful", pair.authResponse());
	}

	@PostMapping("/refresh")
	public ApiResponse<AuthResponse> refresh(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
		String refreshToken = cookieService.readRefreshCookie(httpRequest);
		AuthService.TokenPair pair = authService.refresh(refreshToken, clientIp(httpRequest), httpRequest.getHeader("User-Agent"));
		cookieService.writeRefreshCookie(httpResponse, pair.refreshToken());
		return ApiResponse.ok("Token refreshed", pair.authResponse());
	}

	@PostMapping("/logout")
	public ApiResponse<Void> logout(
			HttpServletRequest httpRequest,
			HttpServletResponse httpResponse,
			@AuthenticationPrincipal AuthPrincipal principal
	) {
		authService.logout(cookieService.readRefreshCookie(httpRequest), principal);
		cookieService.clearRefreshCookie(httpResponse);
		return ApiResponse.okMessage("Logged out successfully");
	}

	@GetMapping("/me")
	public ApiResponse<AuthResponse> me() {
		AuthPrincipal principal = SecurityUtils.requirePrincipal();
		return ApiResponse.ok(authService.me(principal));
	}

	private String clientIp(HttpServletRequest request) {
		String forwarded = request.getHeader("X-Forwarded-For");
		if (forwarded != null && !forwarded.isBlank()) {
			return forwarded.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}
}
