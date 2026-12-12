package com.playnova.modules.auth.service;

import com.playnova.config.PlaynovaProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
public class CookieService {

	private final PlaynovaProperties properties;

	public CookieService(PlaynovaProperties properties) {
		this.properties = properties;
	}

	public void writeRefreshCookie(HttpServletResponse response, String refreshToken) {
		ResponseCookie cookie = ResponseCookie.from(cookieName(), refreshToken)
				.httpOnly(true)
				.secure(properties.getSecurity().getJwt().isRefreshCookieSecure())
				.path("/api/v1/auth")
				.maxAge(Duration.ofDays(properties.getSecurity().getJwt().getRefreshTokenExpiryDays()))
				.sameSite("Lax")
				.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	public void clearRefreshCookie(HttpServletResponse response) {
		ResponseCookie cookie = ResponseCookie.from(cookieName(), "")
				.httpOnly(true)
				.secure(properties.getSecurity().getJwt().isRefreshCookieSecure())
				.path("/api/v1/auth")
				.maxAge(0)
				.sameSite("Lax")
				.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	public String readRefreshCookie(HttpServletRequest request) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return null;
		}
		for (Cookie cookie : cookies) {
			if (cookieName().equals(cookie.getName())) {
				return cookie.getValue();
			}
		}
		return null;
	}

	private String cookieName() {
		return properties.getSecurity().getJwt().getRefreshCookieName();
	}
}
