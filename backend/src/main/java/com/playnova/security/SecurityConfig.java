package com.playnova.security;

import com.playnova.config.PlaynovaProperties;
import java.util.Arrays;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.MediaType;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	private final PlaynovaProperties properties;
	private final JwtAuthenticationFilter jwtAuthenticationFilter;

	public SecurityConfig(PlaynovaProperties properties, JwtAuthenticationFilter jwtAuthenticationFilter) {
		this.properties = properties;
		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.csrf(AbstractHttpConfigurer::disable)
				.cors(Customizer.withDefaults())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(
								"/api/v1/platform/**",
								"/api/v1/auth/send-otp",
								"/api/v1/auth/verify-otp",
								"/api/v1/auth/admin/login",
								"/api/v1/auth/refresh",
								"/api/v1/auth/logout",
								"/actuator/health",
								"/actuator/info",
								"/swagger-ui/**",
								"/swagger-ui.html",
								"/api/docs/**",
								"/v3/api-docs/**"
						).permitAll()
						.requestMatchers(HttpMethod.GET,
								"/api/v1/sports/**",
								"/api/v1/competitions/**",
								"/api/v1/matches/**",
								"/api/v1/teams/**",
								"/api/v1/players/**",
								"/api/v1/contests",
								"/api/v1/contests/*",
								"/api/v1/contests/*/leaderboard",
								"/api/v1/leaderboards/**"
						).permitAll()
						.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
						.requestMatchers("/api/v1/admin/**").hasAnyRole(
								"SUPER_ADMIN",
								"SPORTS_MANAGER",
								"CONTEST_MANAGER",
								"CONTENT_MANAGER",
								"SPONSOR_MANAGER",
								"REWARD_MANAGER",
								"SUPPORT_EXECUTIVE",
								"FINANCE_MANAGER"
						)
						.anyRequest().authenticated()
				)
				.httpBasic(AbstractHttpConfigurer::disable)
				.formLogin(AbstractHttpConfigurer::disable)
				.exceptionHandling(ex -> ex
						.authenticationEntryPoint((request, response, authException) -> {
							response.setStatus(401);
							response.setContentType(MediaType.APPLICATION_JSON_VALUE);
							response.getWriter().write("""
									{"success":false,"message":"Authentication required","errorCode":"UNAUTHORIZED"}
									""");
						})
						.accessDeniedHandler((request, response, accessDeniedException) -> {
							response.setStatus(403);
							response.setContentType(MediaType.APPLICATION_JSON_VALUE);
							response.getWriter().write("""
									{"success":false,"message":"Access denied","errorCode":"FORBIDDEN"}
									""");
						})
				)
				.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		List<String> origins = properties.getSecurity().getCorsAllowedOrigins();
		if (origins == null || origins.isEmpty()) {
			origins = List.of("http://localhost:5173", "http://localhost:5174");
		} else if (origins.size() == 1 && origins.getFirst().contains(",")) {
			origins = Arrays.stream(origins.getFirst().split(","))
					.map(String::trim)
					.filter(s -> !s.isEmpty())
					.toList();
		}
		configuration.setAllowedOrigins(origins);
		configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("*"));
		configuration.setAllowCredentials(true);
		configuration.setExposedHeaders(List.of("X-Correlation-Id", "Set-Cookie"));

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
