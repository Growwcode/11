package com.playnova.integrations.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Development SMS adapter. Logs delivery intent only.
 * OTP values must never be returned from APIs.
 */
@Component
@Profile({"dev", "default", "test"})
public class DevSmsSender implements SmsSender {

	private static final Logger log = LoggerFactory.getLogger(DevSmsSender.class);

	@Override
	public void sendOtp(String mobile, String message) {
		log.info("DEV SMS to {}: {}", mask(mobile), message.replaceAll("\\d{4,6}", "******"));
	}

	private String mask(String mobile) {
		if (mobile == null || mobile.length() < 4) {
			return "****";
		}
		return "******" + mobile.substring(mobile.length() - 4);
	}
}
