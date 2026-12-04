package com.farm2home.auth.controller;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.farm2home.auth.service.AdminAccountService;
import com.farm2home.auth.service.OtpService;
import com.farm2home.auth.service.TokenService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private static final String PHONE = "[6-9]\\d{9}";
	private static final String PHONE_MSG = "must be a valid 10 digit mobile number";
	private static final String NAME = "[\\p{L}][\\p{L} .'-]{1,49}";
	private static final String NAME_MSG = "must be 2-50 letters";

	public record AdminLogin(@NotBlank String username, @NotBlank String password) {
	}

	public record CustomerLogin(@NotBlank @Pattern(regexp = NAME, message = NAME_MSG) String name,
			@NotBlank @Pattern(regexp = PHONE, message = PHONE_MSG) String phone) {
	}

	public record OtpVerify(@NotBlank @Pattern(regexp = NAME, message = NAME_MSG) String name,
			@NotBlank @Pattern(regexp = PHONE, message = PHONE_MSG) String phone,
			@NotBlank @Pattern(regexp = "\\d{6}", message = "must be 6 digits") String otp) {
	}

	private final AdminAccountService admins;
	private final OtpService otps;
	private final TokenService tokens;
	private final boolean otpEnabled;
	private final boolean showOtp;

	public AuthController(AdminAccountService admins, OtpService otps, TokenService tokens,
			@Value("${farm2home.customer.otp-enabled:false}") boolean otpEnabled,
			@Value("${farm2home.otp.show-in-response:false}") boolean showOtp) {
		this.admins = admins;
		this.otps = otps;
		this.tokens = tokens;
		this.otpEnabled = otpEnabled;
		this.showOtp = showOtp;
	}

	@PostMapping("/admin/login")
	public ResponseEntity<Map<String, Object>> adminLogin(@Valid @RequestBody AdminLogin body) {
		if (!admins.isValid(body.username(), body.password())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
		}
		String user = body.username().trim();
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, tokens.loginCookie("ADMIN", user, user).toString())
				.body(Map.of("role", "ADMIN", "id", user, "redirect", "/admin"));
	}

	/**
	 * Customer login with name + mobile number.
	 * If farm2home.customer.otp-enabled=true an OTP is sent first and must be confirmed via /otp/verify.
	 */
	@PostMapping("/customer/login")
	public ResponseEntity<Map<String, Object>> customerLogin(@Valid @RequestBody CustomerLogin body) {
		String name = cleanName(body.name());
		if (!otpEnabled) {
			return loggedInCustomer(name, body.phone());
		}
		String otp = otps.send(body.phone());
		Map<String, Object> res = new LinkedHashMap<>();
		res.put("otpRequired", true);
		res.put("message", "OTP sent to +91 " + body.phone());
		res.put("validSeconds", otps.validSeconds());
		if (showOtp && otps.isDevelopmentMode()) { // never exposed with a real SMS provider
			res.put("demoOtp", otp);
		}
		return ResponseEntity.ok(res);
	}

	@PostMapping("/otp/verify")
	public ResponseEntity<Map<String, Object>> verifyOtp(@Valid @RequestBody OtpVerify body) {
		if (!otpEnabled) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP login is not enabled");
		}
		otps.verify(body.phone(), body.otp());
		return loggedInCustomer(cleanName(body.name()), body.phone());
	}

	private ResponseEntity<Map<String, Object>> loggedInCustomer(String name, String phone) {
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, tokens.loginCookie("CUSTOMER", phone, name).toString())
				.body(Map.of("role", "CUSTOMER", "id", phone, "name", name, "redirect", "/shop"));
	}

	private static String cleanName(String name) {
		return name.trim().replaceAll("\\s+", " ");
	}

	@PostMapping("/logout")
	public ResponseEntity<Map<String, String>> logout() {
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, TokenService.logoutCookie().toString())
				.body(Map.of("message", "Logged out"));
	}

	/** The gateway puts the verified user in these headers (name is URL-encoded UTF-8). */
	@GetMapping("/me")
	public Map<String, String> me(@RequestHeader(value = "X-User-Role", required = false) String role,
			@RequestHeader(value = "X-User-Id", required = false) String id,
			@RequestHeader(value = "X-User-Name", required = false) String name) {
		if (role == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in");
		}
		return Map.of("role", role, "id", id,
				"name", name == null ? id : URLDecoder.decode(name, StandardCharsets.UTF_8));
	}
}
