package com.farm2home.auth.sms;

/** The SMS provider could not deliver the OTP. The message never contains API keys. */
public class SmsException extends RuntimeException {

	public SmsException(String message) {
		super(message);
	}
}
