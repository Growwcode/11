package com.playnova.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "playnova")
public class PlaynovaProperties {

	private final App app = new App();
	private final Security security = new Security();
	private final Compliance compliance = new Compliance();

	public App getApp() {
		return app;
	}

	public Security getSecurity() {
		return security;
	}

	public Compliance getCompliance() {
		return compliance;
	}

	public static class App {
		private String name = "PLAYNOVA";
		private String version = "0.4.0-PHASE4";
		private String displayTimezone = "Asia/Kolkata";

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getVersion() {
			return version;
		}

		public void setVersion(String version) {
			this.version = version;
		}

		public String getDisplayTimezone() {
			return displayTimezone;
		}

		public void setDisplayTimezone(String displayTimezone) {
			this.displayTimezone = displayTimezone;
		}
	}

	public static class Security {
		private List<String> corsAllowedOrigins = new ArrayList<>();
		private final Jwt jwt = new Jwt();
		private final Otp otp = new Otp();
		private final AdminSeed adminSeed = new AdminSeed();

		public List<String> getCorsAllowedOrigins() {
			return corsAllowedOrigins;
		}

		public void setCorsAllowedOrigins(List<String> corsAllowedOrigins) {
			this.corsAllowedOrigins = corsAllowedOrigins;
		}

		public Jwt getJwt() {
			return jwt;
		}

		public Otp getOtp() {
			return otp;
		}

		public AdminSeed getAdminSeed() {
			return adminSeed;
		}

		public static class Jwt {
			private long accessTokenExpiryMinutes = 15;
			private long refreshTokenExpiryDays = 30;
			private String secret = "change-me";
			private String refreshCookieName = "playnova_refresh_token";
			private boolean refreshCookieSecure = false;

			public long getAccessTokenExpiryMinutes() {
				return accessTokenExpiryMinutes;
			}

			public void setAccessTokenExpiryMinutes(long accessTokenExpiryMinutes) {
				this.accessTokenExpiryMinutes = accessTokenExpiryMinutes;
			}

			public long getRefreshTokenExpiryDays() {
				return refreshTokenExpiryDays;
			}

			public void setRefreshTokenExpiryDays(long refreshTokenExpiryDays) {
				this.refreshTokenExpiryDays = refreshTokenExpiryDays;
			}

			public String getSecret() {
				return secret;
			}

			public void setSecret(String secret) {
				this.secret = secret;
			}

			public String getRefreshCookieName() {
				return refreshCookieName;
			}

			public void setRefreshCookieName(String refreshCookieName) {
				this.refreshCookieName = refreshCookieName;
			}

			public boolean isRefreshCookieSecure() {
				return refreshCookieSecure;
			}

			public void setRefreshCookieSecure(boolean refreshCookieSecure) {
				this.refreshCookieSecure = refreshCookieSecure;
			}
		}

		public static class Otp {
			private int expiryMinutes = 5;
			private int maxAttempts = 5;
			private boolean logCodeInDev = true;
			private String devFixedCode = "123456";

			public int getExpiryMinutes() {
				return expiryMinutes;
			}

			public void setExpiryMinutes(int expiryMinutes) {
				this.expiryMinutes = expiryMinutes;
			}

			public int getMaxAttempts() {
				return maxAttempts;
			}

			public void setMaxAttempts(int maxAttempts) {
				this.maxAttempts = maxAttempts;
			}

			public boolean isLogCodeInDev() {
				return logCodeInDev;
			}

			public void setLogCodeInDev(boolean logCodeInDev) {
				this.logCodeInDev = logCodeInDev;
			}

			public String getDevFixedCode() {
				return devFixedCode;
			}

			public void setDevFixedCode(String devFixedCode) {
				this.devFixedCode = devFixedCode;
			}
		}

		public static class AdminSeed {
			private boolean enabled = true;
			private String email = "admin@playnova.local";
			private String password = "ChangeMeAdmin@123";
			private String fullName = "PLAYNOVA Super Admin";

			public boolean isEnabled() {
				return enabled;
			}

			public void setEnabled(boolean enabled) {
				this.enabled = enabled;
			}

			public String getEmail() {
				return email;
			}

			public void setEmail(String email) {
				this.email = email;
			}

			public String getPassword() {
				return password;
			}

			public void setPassword(String password) {
				this.password = password;
			}

			public String getFullName() {
				return fullName;
			}

			public void setFullName(String fullName) {
				this.fullName = fullName;
			}
		}
	}

	public static class Compliance {
		private boolean cashPrizesEnabled = false;
		private boolean requireLegalApprovalBeforePublish = true;

		public boolean isCashPrizesEnabled() {
			return cashPrizesEnabled;
		}

		public void setCashPrizesEnabled(boolean cashPrizesEnabled) {
			this.cashPrizesEnabled = cashPrizesEnabled;
		}

		public boolean isRequireLegalApprovalBeforePublish() {
			return requireLegalApprovalBeforePublish;
		}

		public void setRequireLegalApprovalBeforePublish(boolean requireLegalApprovalBeforePublish) {
			this.requireLegalApprovalBeforePublish = requireLegalApprovalBeforePublish;
		}
	}
}
