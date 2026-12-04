package com.farm2home.auth.sms;

import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Twilio Programmable Messaging (worldwide).
 * API: POST https://api.twilio.com/2010-04-01/Accounts/{AccountSid}/Messages.json (basic auth SID:token)
 * "from" may be a Twilio phone number (+1...) or a Messaging Service SID (MG...).
 */
public class TwilioSmsSender implements SmsSender {

	private final RestClient client;
	private final String accountSid;
	private final String authToken;
	private final String from;
	private final String countryCode;
	private final String template;

	public TwilioSmsSender(RestClient client, String accountSid, String authToken, String from, String countryCode,
			String template) {
		this.client = client;
		this.accountSid = accountSid;
		this.authToken = authToken;
		this.from = from;
		this.countryCode = countryCode;
		this.template = template;
	}

	@Override
	public void sendOtp(String phone, String otp, long validMinutes) {
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("To", countryCode + phone);
		form.add(from.startsWith("MG") ? "MessagingServiceSid" : "From", from);
		form.add("Body", SmsSender.render(template, otp, validMinutes));
		try {
			client.post()
					.uri("https://api.twilio.com/2010-04-01/Accounts/{sid}/Messages.json", accountSid)
					.headers(h -> h.setBasicAuth(accountSid, authToken))
					.contentType(MediaType.APPLICATION_FORM_URLENCODED)
					.body(form)
					.retrieve()
					.toBodilessEntity();
		} catch (RestClientResponseException e) {
			throw new SmsException("Twilio returned HTTP " + e.getStatusCode().value() + ": " + e.getResponseBodyAsString());
		} catch (RestClientException e) {
			throw new SmsException("Twilio could not be reached: " + e.getClass().getSimpleName());
		}
	}
}
