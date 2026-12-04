package com.farm2home.order.client;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Declarative HTTP client - "product-service" is resolved through Eureka. */
@FeignClient(name = "product-service")
public interface ProductClient {

	@GetMapping("/api/products/{id}")
	ProductDto getProduct(@PathVariable("id") Long id);

	@PutMapping("/api/products/{id}/reduce-stock")
	ProductDto reduceStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);

	@PutMapping("/api/products/{id}/restore-stock")
	ProductDto restoreStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);

	record ProductDto(Long id, String name, BigDecimal price, String unit, Integer stock) {
	}
}
