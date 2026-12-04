package com.farm2home.web.controller;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestHeader;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Renders the JSP pages. Access control is done by the api-gateway, which also passes the
 * logged-in user as X-User-Role / X-User-Id headers. Data is loaded in the browser with fetch()
 * calls to /api/**, which the gateway routes to the right microservice.
 */
@Controller
public class PageController {

	/** Order steps shown on the "My orders" timeline (rendered with JSTL). */
	private static final List<String> DELIVERY_STEPS = List.of("PENDING", "APPROVED", "SHIPPED", "DELIVERED");

	/** Indian states and union territories for the checkout address (rendered with JSTL). */
	private static final List<String> STATES = List.of("Andaman and Nicobar Islands", "Andhra Pradesh",
			"Arunachal Pradesh", "Assam", "Bihar", "Chandigarh", "Chhattisgarh",
			"Dadra and Nagar Haveli and Daman and Diu", "Delhi", "Goa", "Gujarat", "Haryana", "Himachal Pradesh",
			"Jammu and Kashmir", "Jharkhand", "Karnataka", "Kerala", "Ladakh", "Lakshadweep", "Madhya Pradesh",
			"Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha", "Puducherry", "Punjab",
			"Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura", "Uttar Pradesh", "Uttarakhand",
			"West Bengal");

	/** Changes on every restart, appended to css/js URLs so browsers never use a stale cached copy. */
	private static final String ASSET_VERSION = Long.toString(System.currentTimeMillis(), 36);

	/** Makes ${userRole}, ${userId}, ${userName} and ${assetVersion} available in every JSP. */
	@ModelAttribute
	public void currentUser(Model model, @RequestHeader(value = "X-User-Role", required = false) String role,
			@RequestHeader(value = "X-User-Id", required = false) String id,
			@RequestHeader(value = "X-User-Name", required = false) String encodedName) {
		model.addAttribute("userRole", role);
		model.addAttribute("userId", id);
		// the gateway URL-encodes the name so non-English names survive the HTTP header
		model.addAttribute("userName", encodedName == null ? id : URLDecoder.decode(encodedName, StandardCharsets.UTF_8));
		model.addAttribute("assetVersion", ASSET_VERSION);
	}

	/** Welcome page: choose Admin or Customer login. Already logged-in users go to their home page. */
	@GetMapping("/")
	public String welcome(Model model, @RequestHeader(value = "X-User-Role", required = false) String role) {
		if ("ADMIN".equals(role)) {
			return "redirect:/admin";
		}
		if ("CUSTOMER".equals(role)) {
			return "redirect:/shop";
		}
		model.addAttribute("page", "welcome");
		model.addAttribute("title", "Welcome");
		return "welcome";
	}

	@GetMapping("/login/admin")
	public String adminLogin(Model model) {
		model.addAttribute("page", "login");
		model.addAttribute("title", "Admin login");
		return "login-admin";
	}

	@GetMapping("/login/customer")
	public String customerLogin(Model model) {
		model.addAttribute("page", "login");
		model.addAttribute("title", "Customer login");
		return "login-customer";
	}

	@GetMapping("/logout")
	public String logout(HttpServletResponse response) {
		ResponseCookie clear = ResponseCookie.from("F2H_TOKEN", "").httpOnly(true).sameSite("Lax").path("/").maxAge(0)
				.build();
		response.addHeader(HttpHeaders.SET_COOKIE, clear.toString());
		return "redirect:/";
	}

	@GetMapping("/shop")
	public String shop(Model model) {
		model.addAttribute("page", "shop");
		model.addAttribute("title", "Fresh from the farm");
		return "shop";
	}

	@GetMapping("/cart")
	public String cart(Model model) {
		model.addAttribute("page", "cart");
		model.addAttribute("title", "Your basket");
		model.addAttribute("states", STATES);
		return "cart";
	}

	@GetMapping("/track")
	public String track(Model model) {
		model.addAttribute("page", "track");
		model.addAttribute("title", "My orders");
		model.addAttribute("steps", DELIVERY_STEPS);
		return "track";
	}

	@GetMapping("/admin")
	public String admin(Model model) {
		model.addAttribute("page", "admin");
		model.addAttribute("title", "Admin dashboard");
		model.addAttribute("steps", DELIVERY_STEPS);
		return "admin";
	}
}
