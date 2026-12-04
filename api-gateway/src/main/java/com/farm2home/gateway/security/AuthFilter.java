package com.farm2home.gateway.security;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Central security check for the whole website.
 * <ul>
 * <li>Verifies the signed F2H_TOKEN cookie issued by auth-service.</li>
 * <li>Passes the verified user to the services as X-User-Role / X-User-Id headers
 * (any client-supplied values of these headers are removed first).</li>
 * <li>Not logged in: pages redirect to the welcome page "/", APIs get 401.</li>
 * <li>Wrong role: pages redirect to the user's own home page, APIs get 403.</li>
 * </ul>
 */
@Component
public class AuthFilter implements GlobalFilter, Ordered {

	public static final String COOKIE = "F2H_TOKEN";
	public static final String ROLE_HEADER = "X-User-Role";
	public static final String ID_HEADER = "X-User-Id";
	/** Display name, URL-encoded UTF-8 (header values must be ASCII). */
	public static final String NAME_HEADER = "X-User-Name";
	private static final String ADMIN = "ADMIN";
	private static final String CUSTOMER = "CUSTOMER";
	/** A role no user has - used for service-to-service endpoints. */
	private static final String INTERNAL = "INTERNAL";

	private record User(String role, String id, String name) {
	}

	private final byte[] secret;

	public AuthFilter(@Value("${farm2home.auth.secret}") String secret) {
		this.secret = secret.getBytes(StandardCharsets.UTF_8);
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String path = exchange.getRequest().getURI().getPath();
		HttpMethod method = exchange.getRequest().getMethod();
		HttpCookie cookie = exchange.getRequest().getCookies().getFirst(COOKIE);
		User user = cookie == null ? null : verify(cookie.getValue());

		ServerWebExchange forwarded = exchange.mutate().request(r -> r.headers(h -> {
			h.remove(ROLE_HEADER);
			h.remove(ID_HEADER);
			h.remove(NAME_HEADER);
			if (user != null) {
				h.set(ROLE_HEADER, user.role());
				h.set(ID_HEADER, user.id());
				h.set(NAME_HEADER, URLEncoder.encode(user.name(), StandardCharsets.UTF_8));
			}
		})).build();

		if (isPublic(path)) {
			return chain.filter(forwarded);
		}
		boolean api = path.startsWith("/api/");
		if (user == null) {
			return api ? json(exchange.getResponse(), HttpStatus.UNAUTHORIZED, "Please log in")
					: redirect(exchange.getResponse(), "/");
		}
		String required = requiredRole(method, path);
		if (required != null && !required.equals(user.role())) {
			return api ? json(exchange.getResponse(), HttpStatus.FORBIDDEN, "You are not allowed to do this")
					: redirect(exchange.getResponse(), ADMIN.equals(user.role()) ? "/admin" : "/shop");
		}
		return chain.filter(forwarded);
	}

	private static boolean isPublic(String path) {
		return path.equals("/") || path.equals("/login/admin") || path.equals("/login/customer")
				|| path.equals("/logout") || path.equals("/favicon.ico") || path.equals("/error")
				|| path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/")
				|| path.startsWith("/api/auth/");
	}

	/** null = any logged-in user. */
	private static String requiredRole(HttpMethod method, String path) {
		// service-to-service endpoints: never callable from the browser
		if (path.matches("/api/products/\\d+/(reduce|restore)-stock") || path.matches("/api/deliveries/\\d+/status")
				|| (path.equals("/api/deliveries") && HttpMethod.POST.equals(method))) {
			return INTERNAL;
		}
		if (path.equals("/admin") || path.startsWith("/admin/")) {
			return ADMIN;
		}
		if (path.equals("/cart") || path.equals("/track")) {
			return CUSTOMER;
		}
		if (path.startsWith("/api/products")) {
			return HttpMethod.GET.equals(method) ? null : ADMIN;
		}
		if (path.startsWith("/api/orders")) {
			// customers place orders; GET is filtered per user inside order-service;
			// changing an order's status (approve / ship / deliver / cancel) is admin only
			if (HttpMethod.POST.equals(method)) {
				return CUSTOMER;
			}
			return HttpMethod.GET.equals(method) ? null : ADMIN;
		}
		if (path.startsWith("/api/deliveries")) {
			// customers may only look up the delivery of an order (ownership checked in delivery-service)
			return HttpMethod.GET.equals(method) && path.startsWith("/api/deliveries/order/") ? null : ADMIN;
		}
		return null;
	}

	private User verify(String token) {
		try {
			int dot = token.indexOf('.');
			if (dot < 1) {
				return null;
			}
			String payload = token.substring(0, dot);
			byte[] signature = Base64.getUrlDecoder().decode(token.substring(dot + 1));
			if (!MessageDigest.isEqual(hmac(payload), signature)) {
				return null;
			}
			// ROLE|b64(id)|b64(name)|expiry
			String[] parts = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8).split("\\|");
			if (parts.length != 4) {
				return null;
			}
			if (Instant.now().getEpochSecond() > Long.parseLong(parts[3])) {
				return null;
			}
			return new User(parts[0], unb64(parts[1]), unb64(parts[2]));
		} catch (RuntimeException e) {
			return null;
		}
	}

	private static String unb64(String value) {
		return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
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

	private static Mono<Void> redirect(ServerHttpResponse response, String location) {
		response.setStatusCode(HttpStatus.FOUND);
		response.getHeaders().setLocation(URI.create(location));
		return response.setComplete();
	}

	private static Mono<Void> json(ServerHttpResponse response, HttpStatus status, String message) {
		response.setStatusCode(status);
		response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
		byte[] body = ("{\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
		return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
	}
}
