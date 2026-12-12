package com.playnova.integrations.sms;

public interface SmsSender {
	void sendOtp(String mobile, String message);
}
