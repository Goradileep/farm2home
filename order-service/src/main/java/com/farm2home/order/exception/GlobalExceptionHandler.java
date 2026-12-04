package com.farm2home.order.exception;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import feign.FeignException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Pattern MESSAGE = Pattern.compile("\"message\"\\s*:\\s*\"([^\"]*)\"");

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, String>> handleStatus(ResponseStatusException ex) {
		return ResponseEntity.status(ex.getStatusCode()).body(Map.of("message", String.valueOf(ex.getReason())));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
		String msg = ex.getBindingResult().getFieldErrors().stream()
				.map(e -> e.getField() + " " + e.getDefaultMessage())
				.collect(Collectors.joining(", "));
		return ResponseEntity.badRequest().body(Map.of("message", msg));
	}

	/** Pass on the error from another microservice (e.g. "Product 9 not found"). */
	@ExceptionHandler(FeignException.class)
	public ResponseEntity<Map<String, String>> handleFeign(FeignException ex) {
		if (ex.status() <= 0) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
					.body(Map.of("message", "A required service is not available, please try again shortly"));
		}
		Matcher m = MESSAGE.matcher(ex.contentUTF8());
		String msg = m.find() ? m.group(1) : "Downstream service error (" + ex.status() + ")";
		return ResponseEntity.status(ex.status()).body(Map.of("message", msg));
	}
}
