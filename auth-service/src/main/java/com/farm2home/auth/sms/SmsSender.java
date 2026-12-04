package com.farm2home.auth.sms;

/** Sends the login OTP to a customer's phone. One implementation per SMS provider. */
public interface SmsSender {

	/**
	 * @param phone        10-digit Indian mobile number (without +91)
	 * @param otp          6-digit one-time password
	 * @param validMinutes how long the OTP is valid
	 * @throws SmsException if the provider did not accept the message
	 */
	void sendOtp(String phone, String otp, long validMinutes);

	/** true only for the development sender that prints the OTP instead of sending it. */
	default boolean isDevelopmentMode() {
		return false;
	}

	/** Turns the configured message template into the SMS text. */
	static String render(String template, String otp, long validMinutes) {
		return template.replace("{otp}", otp).replace("{minutes}", Long.toString(validMinutes));
	}
}
