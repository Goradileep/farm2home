package com.farm2home.auth.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Development only: prints the OTP in the auth-service console instead of sending an SMS. */
public class ConsoleSmsSender implements SmsSender {

	private static final Logger log = LoggerFactory.getLogger(ConsoleSmsSender.class);

	@Override
	public void sendOtp(String phone, String otp, long validMinutes) {
		log.warn("[DEV MODE - no SMS sent] OTP for {} is {} (valid {} min). "
				+ "Configure a real provider in auth-service/sms.properties", phone, otp, validMinutes);
	}

	@Override
	public boolean isDevelopmentMode() {
		return true;
	}
}
