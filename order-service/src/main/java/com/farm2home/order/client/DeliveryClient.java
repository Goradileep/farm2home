package com.farm2home.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/** Declarative HTTP client - "delivery-service" is resolved through Eureka. */
@FeignClient(name = "delivery-service")
public interface DeliveryClient {

	@PostMapping("/api/deliveries")
	DeliveryDto createDelivery(@RequestBody DeliveryRequest request);

	/** status: SHIPPED, DELIVERED or CANCELLED */
	@PutMapping("/api/deliveries/{id}/status")
	DeliveryDto changeStatus(@PathVariable("id") Long id, @RequestParam("status") String status);

	record DeliveryRequest(Long orderId, String customerName, String phone, String address) {
	}

	record DeliveryDto(Long id, Long orderId, String status) {
	}
}
