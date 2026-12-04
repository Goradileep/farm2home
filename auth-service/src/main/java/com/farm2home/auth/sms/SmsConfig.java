package com.farm2home.auth.sms;

import java.time.Duration;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** Picks the SMS provider from farm2home.sms.provider (set in auth-service/sms.properties). */
@Configuration
public class SmsConfig {

	private static final Logger log = LoggerFactory.getLogger(SmsConfig.class);

	@Bean
	SmsSender smsSender(Environment env) {
		String provider = env.getProperty("farm2home.sms.provider", "console").trim().toLowerCase(Locale.ROOT);
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Duration.ofSeconds(5));
		factory.setReadTimeout(Duration.ofSeconds(10));
		RestClient client = RestClient.builder().requestFactory(factory).build();

		String countryCode = env.getProperty("farm2home.sms.country-code", "+91");
		String message = env.getProperty("farm2home.sms.message",
				"Your Farm2Home login OTP is {otp}. It is valid for {minutes} minutes. Do not share it with anyone.");

		SmsSender sender = switch (provider) {
			case "smsgate" -> new AndroidSmsGatewaySender(client,
					required(env, "farm2home.sms.smsgate.url"),
					required(env, "farm2home.sms.smsgate.username"),
					required(env, "farm2home.sms.smsgate.password"),
					countryCode, message);
			case "2factor" -> new TwoFactorSmsSender(client, required(env, "farm2home.sms.2factor.api-key"),
					env.getProperty("farm2home.sms.2factor.template-name", ""));
			case "fast2sms" -> new Fast2SmsSender(client, required(env, "farm2home.sms.fast2sms.api-key"));
			case "twilio" -> new TwilioSmsSender(client,
					required(env, "farm2home.sms.twilio.account-sid"),
					required(env, "farm2home.sms.twilio.auth-token"),
					required(env, "farm2home.sms.twilio.from"),
					countryCode, message);
			case "console" -> new ConsoleSmsSender();
			default -> throw new IllegalStateException("Unknown farm2home.sms.provider '" + provider
					+ "'. Use one of: smsgate, 2factor, fast2sms, twilio, console");
		};
		if (sender.isDevelopmentMode()) {
			log.warn("SMS provider = console: OTPs are NOT sent by SMS, they are printed here. "
					+ "Set a real provider in auth-service/sms.properties");
		} else {
			log.info("SMS provider = {}", provider);
		}
		return sender;
	}

	private static String required(Environment env, String key) {
		String value = env.getProperty(key, "").trim();
		if (value.isEmpty()) {
			throw new IllegalStateException("Missing '" + key + "' in auth-service/sms.properties");
		}
		return value;
	}
}
