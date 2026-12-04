package com.farm2home.product.controller;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.farm2home.product.entity.Product;
import com.farm2home.product.entity.ProductImage;
import com.farm2home.product.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService service;

	public ProductController(ProductService service) {
		this.service = service;
	}

	@GetMapping
	public List<Product> list(@RequestParam(required = false) String category,
			@RequestParam(required = false) String search) {
		return service.findAll(category, search);
	}

	@GetMapping("/categories")
	public List<String> categories() {
		return service.categories();
	}

	@GetMapping("/{id}")
	public Product get(@PathVariable Long id) {
		return service.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Product create(@Valid @RequestBody Product product) {
		return service.create(product);
	}

	@PutMapping("/{id}")
	public Product update(@PathVariable Long id, @Valid @RequestBody Product product) {
		return service.update(id, product);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}

	/** Admin uploads a photo (multipart field "file"); it is auto-rotated, cropped to 4:3 and resized to 800x600. */
	@PostMapping(path = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public Product uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
		if (file.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please choose an image file");
		}
		return service.uploadImage(id, file.getBytes());
	}

	@DeleteMapping("/{id}/image")
	public Product removeImage(@PathVariable Long id) {
		return service.removeImage(id);
	}

	@GetMapping("/{id}/image")
	public ResponseEntity<byte[]> image(@PathVariable Long id) {
		ProductImage image = service.getImage(id);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(image.getContentType()))
				// URL carries ?v=<timestamp>, so the browser may cache it for a long time
				.cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePrivate())
				.body(image.getData());
	}

	/** Called by order-service when an order is cancelled. */
	@PutMapping("/{id}/restore-stock")
	public Product restoreStock(@PathVariable Long id, @RequestParam int quantity) {
		return service.restoreStock(id, quantity);
	}

	/** Called by order-service when an order is placed. */
	@PutMapping("/{id}/reduce-stock")
	public Product reduceStock(@PathVariable Long id, @RequestParam int quantity) {
		return service.reduceStock(id, quantity);
	}
}
