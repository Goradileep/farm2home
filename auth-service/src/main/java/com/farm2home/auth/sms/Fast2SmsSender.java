package com.farm2home.auth.sms;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Fast2SMS (India) "OTP" route - sends "Your OTP: 123456" using Fast2SMS's own template.
 * API: GET https://www.fast2sms.com/dev/bulkV2?route=otp&variables_values=OTP&numbers=PHONE (header authorization=API_KEY)
 */
public class Fast2SmsSender implements SmsSender {

	private final RestClient client;
	private final String apiKey;

	public Fast2SmsSender(RestClient client, String apiKey) {
		this.client = client;
		this.apiKey = apiKey;
	}

	@Override
	public void sendOtp(String phone, String otp, long validMinutes) {
		String body;
		try {
			body = client.get()
					.uri("https://www.fast2sms.com/dev/bulkV2?route=otp&variables_values={otp}&numbers={phone}&flash=0",
							otp, phone)
					.header("authorization", apiKey)
					.header("cache-control", "no-cache")
					.retrieve().body(String.class);
		} catch (RestClientResponseException e) {
			throw new SmsException("Fast2SMS returned HTTP " + e.getStatusCode().value() + ": " + e.getResponseBodyAsString());
		} catch (RestClientException e) {
			throw new SmsException("Fast2SMS could not be reached: " + e.getClass().getSimpleName());
		}
		if (body == null || !body.replace(" ", "").contains("\"return\":true")) {
			throw new SmsException("Fast2SMS rejected the request: " + body);
		}
	}
}
