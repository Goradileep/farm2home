package com.farm2home.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

/**
 * Creates the signed login token:
 * base64url("ROLE|b64(id)|b64(name)|expiryEpochSeconds") + "." + base64url(HMAC-SHA256).
 * id = admin username or customer mobile number, name = display name.
 * The api-gateway verifies it with the same secret on every request.
 */
@Service
public class TokenService {

	public static final String COOKIE = "F2H_TOKEN";

	private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();

	private final byte[] secret;
	private final Duration ttl;

	public TokenService(@Value("${farm2home.auth.secret}") String secret,
			@Value("${farm2home.auth.token-hours:12}") long hours) {
		this.secret = secret.getBytes(StandardCharsets.UTF_8);
		this.ttl = Duration.ofHours(hours);
		if (secret.startsWith("farm2home-dev-secret")) {
			org.slf4j.LoggerFactory.getLogger(TokenService.class).warn(
					"Using the DEVELOPMENT login-token secret. Set FARM2HOME_AUTH_SECRET before deploying!");
		}
	}

	public ResponseCookie loginCookie(String role, String id, String name) {
		long exp = Instant.now().plus(ttl).getEpochSecond();
		String data = role + "|" + b64(id) + "|" + b64(name) + "|" + exp;
		String payload = B64.encodeToString(data.getBytes(StandardCharsets.UTF_8));
		String token = payload + "." + B64.encodeToString(hmac(payload));
		return ResponseCookie.from(COOKIE, token).httpOnly(true).sameSite("Lax").path("/").maxAge(ttl).build();
	}

	public static ResponseCookie logoutCookie() {
		return ResponseCookie.from(COOKIE, "").httpOnly(true).sameSite("Lax").path("/").maxAge(0).build();
	}

	private static String b64(String value) {
		return B64.encodeToString(value.getBytes(StandardCharsets.UTF_8));
	}

	private byte[] hmac(String data) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secret, "HmacSHA256"));
			return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException(e);
		}
	}
}
