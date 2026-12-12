package com.playnova.modules.auth.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class SendOtpRequest {

	@NotBlank
	@Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
	private String mobile;

	@NotBlank
	@Pattern(regexp = "LOGIN|REGISTER|RECOVERY", message = "purpose must be LOGIN, REGISTER, or RECOVERY")
	private String purpose;

	@AssertTrue(message = "Terms and privacy consent is required for registration")
	public boolean isConsentValid() {
		if (!"REGISTER".equalsIgnoreCase(purpose)) {
			return true;
		}
		return Boolean.TRUE.equals(termsAccepted) && Boolean.TRUE.equals(privacyAccepted);
	}

	private Boolean termsAccepted;
	private Boolean privacyAccepted;

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public Boolean getTermsAccepted() {
		return termsAccepted;
	}

	public void setTermsAccepted(Boolean termsAccepted) {
		this.termsAccepted = termsAccepted;
	}

	public Boolean getPrivacyAccepted() {
		return privacyAccepted;
	}

	public void setPrivacyAccepted(Boolean privacyAccepted) {
		this.privacyAccepted = privacyAccepted;
	}
}
