package com.farm2home.order.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.farm2home.order.dto.OrderRequest;
import com.farm2home.order.dto.StatusUpdateRequest;
import com.farm2home.order.entity.CustomerOrder;
import com.farm2home.order.service.OrderService;

import jakarta.validation.Valid;

/**
 * X-User-Role / X-User-Id are set by the api-gateway after it verifies the login token.
 * A CUSTOMER only ever sees and places orders for their own mobile number.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private static final String ROLE = "X-User-Role";
	private static final String USER = "X-User-Id";

	private final OrderService service;

	public OrderController(OrderService service) {
		this.service = service;
	}

	private static boolean isCustomer(String role) {
		return "CUSTOMER".equals(role);
	}

	@GetMapping
	public List<CustomerOrder> list(@RequestParam(required = false) String phone,
			@RequestHeader(value = ROLE, required = false) String role,
			@RequestHeader(value = USER, required = false) String user) {
		if (isCustomer(role)) {
			return service.findByPhone(user);
		}
		return (phone == null || phone.isBlank()) ? service.findAll() : service.findByPhone(phone.trim());
	}

	@GetMapping("/{id}")
	public CustomerOrder get(@PathVariable Long id, @RequestHeader(value = ROLE, required = false) String role,
			@RequestHeader(value = USER, required = false) String user) {
		CustomerOrder order = service.findById(id);
		if (isCustomer(role) && !order.getPhone().equals(user)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order " + id + " not found");
		}
		return order;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CustomerOrder place(@Valid @RequestBody OrderRequest request,
			@RequestHeader(value = ROLE, required = false) String role,
			@RequestHeader(value = USER, required = false) String user) {
		if (isCustomer(role)) {
			request = request.withPhone(user); // always the logged-in mobile number
		}
		return service.placeOrder(request);
	}

	/** Admin only (enforced by the api-gateway): approve / ship / deliver / cancel. */
	@PutMapping("/{id}/status")
	public CustomerOrder changeStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
		return service.changeStatus(id, request.status());
	}
}
