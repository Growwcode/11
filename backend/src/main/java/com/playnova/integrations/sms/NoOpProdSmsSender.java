package com.playnova.integrations.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Production placeholder until a licensed SMS provider is configured.
 */
@Component
@Profile("prod")
public class NoOpProdSmsSender implements SmsSender {

	private static final Logger log = LoggerFactory.getLogger(NoOpProdSmsSender.class);

	@Override
	public void sendOtp(String mobile, String message) {
		log.warn("SMS provider not configured. OTP not delivered for mobile ending {}",
				mobile == null || mobile.length() < 4 ? "****" : mobile.substring(mobile.length() - 4));
	}
}
