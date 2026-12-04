package com.farm2home.delivery.delivery_to_home.controller;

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

import com.farm2home.delivery.delivery_to_home.dto.DeliveryUpdateRequest;
import com.farm2home.delivery.delivery_to_home.entity.Delivery;
import com.farm2home.delivery.delivery_to_home.entity.DeliveryStatus;
import com.farm2home.delivery.delivery_to_home.service.DeliveryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

	private final DeliveryService service;

	public DeliveryController(DeliveryService service) {
		this.service = service;
	}

	@GetMapping
	public List<Delivery> list(@RequestParam(required = false) DeliveryStatus status) {
		return service.findAll(status);
	}

	@GetMapping("/statuses")
	public DeliveryStatus[] statuses() {
		return DeliveryStatus.values();
	}

	@GetMapping("/{id}")
	public Delivery get(@PathVariable Long id) {
		return service.findById(id);
	}

	/** X-User-Role / X-User-Id come from the api-gateway; customers only see their own deliveries. */
	@GetMapping("/order/{orderId}")
	public Delivery byOrder(@PathVariable Long orderId,
			@RequestHeader(value = "X-User-Role", required = false) String role,
			@RequestHeader(value = "X-User-Id", required = false) String user) {
		Delivery delivery = service.findByOrderId(orderId);
		if ("CUSTOMER".equals(role) && !delivery.getPhone().equals(user)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No delivery for order " + orderId);
		}
		return delivery;
	}

	/** Called by order-service when the admin approves an order. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Delivery create(@Valid @RequestBody Delivery delivery) {
		return service.create(delivery);
	}

	/** Internal: called by order-service only (blocked at the api-gateway). */
	@PutMapping("/{id}/status")
	public Delivery changeStatus(@PathVariable Long id, @RequestParam DeliveryStatus status) {
		return service.changeStatus(id, status);
	}

	/** Admin page: set delivery agent / expected date. */
	@PutMapping("/{id}")
	public Delivery update(@PathVariable Long id, @RequestBody DeliveryUpdateRequest request) {
		return service.update(id, request);
	}
}
