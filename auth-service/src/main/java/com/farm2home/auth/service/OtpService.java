package com.farm2home.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.farm2home.auth.sms.SmsException;
import com.farm2home.auth.sms.SmsSender;

/**
 * Generates 6-digit one-time passwords, sends them by SMS and checks them.
 * Protections: OTP expiry, single use, limited wrong attempts, resend cooldown and an hourly
 * SMS limit per number (stops people using the form to spam a number or run up the SMS bill).
 */
@Service
public class OtpService {

	private static final Logger log = LoggerFactory.getLogger(OtpService.class);

	private record Pending(String otp, Instant expiresAt, Instant sentAt, int attempts) {
	}

	private final SecureRandom random = new SecureRandom();
	private final Map<String, Pending> pending = new ConcurrentHashMap<>();
	private final Map<String, Deque<Instant>> sendHistory = new ConcurrentHashMap<>();
	private final SmsSender sms;
	private final long validSeconds;
	private final long resendAfterSeconds;
	private final int maxAttempts;
	private final int maxPerHour;

	public OtpService(SmsSender sms,
			@Value("${farm2home.otp.valid-seconds:300}") long validSeconds,
			@Value("${farm2home.otp.resend-after-seconds:30}") long resendAfterSeconds,
			@Value("${farm2home.otp.max-attempts:5}") int maxAttempts,
			@Value("${farm2home.otp.max-per-hour:5}") int maxPerHour) {
		this.sms = sms;
		this.validSeconds = validSeconds;
		this.resendAfterSeconds = resendAfterSeconds;
		this.maxAttempts = maxAttempts;
		this.maxPerHour = maxPerHour;
	}

	public long validSeconds() {
		return validSeconds;
	}

	public boolean isDevelopmentMode() {
		return sms.isDevelopmentMode();
	}

	/** Sends a new OTP by SMS and returns it (only exposed to the page in development mode). */
	public String send(String phone) {
		Instant now = Instant.now();
		Pending existing = pending.get(phone);
		if (existing != null && existing.sentAt().plusSeconds(resendAfterSeconds).isAfter(now)) {
			long wait = resendAfterSeconds - Duration.between(existing.sentAt(), now).toSeconds();
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
					"Please wait " + wait + " seconds before requesting a new OTP");
		}

		Deque<Instant> history = sendHistory.computeIfAbsent(phone, p -> new ArrayDeque<>());
		synchronized (history) {
			while (!history.isEmpty() && history.peekFirst().isBefore(now.minus(Duration.ofHours(1)))) {
				history.pollFirst();
			}
			if (history.size() >= maxPerHour) {
				throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
						"Too many OTP requests for this number. Please try again later");
			}
			history.addLast(now);
		}

		String otp = String.format("%06d", random.nextInt(1_000_000));
		try {
			sms.sendOtp(phone, otp, Math.max(1, validSeconds / 60));
		} catch (SmsException e) {
			log.error("Could not send OTP SMS to {}: {}", mask(phone), e.getMessage());
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
					"Could not send the OTP SMS right now. Please try again in a minute");
		}
		pending.put(phone, new Pending(otp, now.plusSeconds(validSeconds), now, 0));
		log.info("OTP sent to {}", mask(phone));
		return otp;
	}

	public void verify(String phone, String otp) {
		Pending p = pending.get(phone);
		if (p == null || p.expiresAt().isBefore(Instant.now())) {
			pending.remove(phone);
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP expired or not requested. Please request a new OTP");
		}
		boolean matches = MessageDigest.isEqual(p.otp().getBytes(StandardCharsets.US_ASCII),
				otp.trim().getBytes(StandardCharsets.US_ASCII));
		if (!matches) {
			int attempts = p.attempts() + 1;
			if (attempts >= maxAttempts) {
				pending.remove(phone);
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Too many wrong attempts. Please request a new OTP");
			}
			pending.put(phone, new Pending(p.otp(), p.expiresAt(), p.sentAt(), attempts));
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Incorrect OTP, " + (maxAttempts - attempts) + " attempt(s) left");
		}
		pending.remove(phone); // one-time use
	}

	/** 98******10 - phone numbers are not written to logs in full. */
	private static String mask(String phone) {
		return phone.length() < 4 ? "****" : phone.substring(0, 2) + "******" + phone.substring(phone.length() - 2);
	}
}
