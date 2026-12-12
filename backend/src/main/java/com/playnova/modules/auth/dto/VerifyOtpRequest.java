package com.playnova.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class VerifyOtpRequest {

	@NotBlank
	@Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
	private String mobile;

	@NotBlank
	@Pattern(regexp = "^\\d{6}$", message = "OTP must be 6 digits")
	private String otp;

	@NotBlank
	@Pattern(regexp = "LOGIN|REGISTER|RECOVERY", message = "purpose must be LOGIN, REGISTER, or RECOVERY")
	private String purpose;

	@Size(min = 2, max = 80)
	private String fullName;

	private Boolean termsAccepted;
	private Boolean privacyAccepted;

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public String getPurpose() {
		return purpose;
	}

	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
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
