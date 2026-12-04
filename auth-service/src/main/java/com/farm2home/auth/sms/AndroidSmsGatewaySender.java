package com.farm2home.auth.sms;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * FREE / open source: "SMS Gateway for Android" (https://github.com/capcom6/android-sms-gateway, Apache-2.0).
 * The app runs on your own Android phone and sends the OTP from the phone's SIM card, so there is no
 * per-message charge beyond your mobile plan.
 * <p>
 * API: POST {url}/message (basic auth) with {"message": "...", "phoneNumbers": ["+91..."]}
 * <ul>
 * <li>Local server mode: url = http://PHONE_IP:8080 (phone and PC on the same Wi-Fi)</li>
 * <li>Cloud mode: url = https://api.sms-gate.app/3rdparty/v1 (works from anywhere)</li>
 * </ul>
 */
public class AndroidSmsGatewaySender implements SmsSender {

	private final RestClient client;
	private final String url;
	private final String username;
	private final String password;
	private final String countryCode;
	private final String template;

	public AndroidSmsGatewaySender(RestClient client, String url, String username, String password, String countryCode,
			String template) {
		this.client = client;
		this.url = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
		this.username = username;
		this.password = password;
		this.countryCode = countryCode;
		this.template = template;
	}

	@Override
	public void sendOtp(String phone, String otp, long validMinutes) {
		Map<String, Object> body = Map.of(
				"message", SmsSender.render(template, otp, validMinutes),
				"phoneNumbers", List.of(countryCode + phone));
		try {
			client.post()
					.uri(url + "/message")
					.headers(h -> h.setBasicAuth(username, password))
					.contentType(MediaType.APPLICATION_JSON)
					.body(body)
					.retrieve()
					.toBodilessEntity(); // 202 Accepted = the phone has queued the SMS
		} catch (RestClientResponseException e) {
			String hint = e.getStatusCode().value() == 401 ? " (check username/password shown in the app)" : "";
			throw new SmsException("SMS Gateway returned HTTP " + e.getStatusCode().value() + hint + ": "
					+ e.getResponseBodyAsString());
		} catch (RestClientException e) {
			throw new SmsException("SMS Gateway phone not reachable at " + url
					+ " - is the app running and the server started? (" + e.getClass().getSimpleName() + ")");
		}
	}
}
