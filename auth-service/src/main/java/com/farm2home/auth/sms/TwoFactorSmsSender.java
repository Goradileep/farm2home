package com.farm2home.auth.sms;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * 2Factor.in OTP API (India). Uses 2Factor's own DLT-approved OTP template, so no DLT registration is needed.
 * API: GET https://2factor.in/API/V1/{api_key}/SMS/{phone}/{otp}[/{template_name}]
 */
public class TwoFactorSmsSender implements SmsSender {

	private final RestClient client;
	private final String apiKey;
	private final String templateName;

	public TwoFactorSmsSender(RestClient client, String apiKey, String templateName) {
		this.client = client;
		this.apiKey = apiKey;
		this.templateName = templateName == null ? "" : templateName.trim();
	}

	@Override
	public void sendOtp(String phone, String otp, long validMinutes) {
		String body;
		try {
			body = templateName.isEmpty()
					? client.get().uri("https://2factor.in/API/V1/{key}/SMS/{phone}/{otp}", apiKey, phone, otp)
							.retrieve().body(String.class)
					: client.get().uri("https://2factor.in/API/V1/{key}/SMS/{phone}/{otp}/{tpl}", apiKey, phone, otp,
							templateName).retrieve().body(String.class);
		} catch (RestClientResponseException e) {
			throw new SmsException("2Factor returned HTTP " + e.getStatusCode().value() + ": " + e.getResponseBodyAsString());
		} catch (RestClientException e) {
			throw new SmsException("2Factor could not be reached: " + e.getClass().getSimpleName());
		}
		if (body == null || !body.replace(" ", "").contains("\"Status\":\"Success\"")) {
			throw new SmsException("2Factor rejected the request: " + body);
		}
	}
}
