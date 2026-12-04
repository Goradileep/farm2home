package com.farm2home.product.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.farm2home.product.entity.Product;
import com.farm2home.product.entity.ProductImage;
import com.farm2home.product.repository.ProductImageRepository;
import com.farm2home.product.repository.ProductRepository;

@Service
@Transactional(readOnly = true)
public class ProductService {

	private final ProductRepository repository;
	private final ProductImageRepository imageRepository;
	private final ImageProcessor imageProcessor;

	public ProductService(ProductRepository repository, ProductImageRepository imageRepository,
			ImageProcessor imageProcessor) {
		this.repository = repository;
		this.imageRepository = imageRepository;
		this.imageProcessor = imageProcessor;
	}

	public List<Product> findAll(String category, String search) {
		if (search != null && !search.isBlank()) {
			return repository.findByNameContainingIgnoreCaseOrderByNameAsc(search.trim());
		}
		if (category != null && !category.isBlank()) {
			return repository.findByCategoryIgnoreCaseOrderByNameAsc(category.trim());
		}
		return repository.findAll();
	}

	public Product findById(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found"));
	}

	public List<String> categories() {
		return repository.findAllCategories();
	}

	@Transactional
	public Product create(Product product) {
		product.setId(null);
		product.setImageUrl(null); // only set by uploadImage
		return repository.save(product);
	}

	@Transactional
	public Product update(Long id, Product changes) {
		Product existing = findById(id); // managed entity - Hibernate dirty checking saves the changes
		existing.setName(changes.getName());
		existing.setCategory(changes.getCategory());
		existing.setDescription(changes.getDescription());
		existing.setPrice(changes.getPrice());
		existing.setUnit(changes.getUnit());
		existing.setStock(changes.getStock());
		existing.setFarmerName(changes.getFarmerName());
		return existing;
	}

	@Transactional
	public void delete(Long id) {
		Product product = findById(id);
		imageRepository.findById(id).ifPresent(imageRepository::delete);
		repository.delete(product);
	}

	@Transactional
	public Product reduceStock(Long id, int quantity) {
		if (quantity <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");
		}
		Product product = findById(id);
		if (repository.reduceStock(id, quantity) == 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Only " + product.getStock() + " " + product.getUnit() + " of " + product.getName() + " left");
		}
		return repository.findById(id).orElseThrow();
	}

	@Transactional
	public Product restoreStock(Long id, int quantity) {
		if (quantity <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");
		}
		findById(id);
		repository.restoreStock(id, quantity);
		return repository.findById(id).orElseThrow();
	}

	// ---------- images ----------

	/** Processes the upload (auto orientation / crop / resize) and stores it. */
	@Transactional
	public Product uploadImage(Long id, byte[] upload) {
		Product product = findById(id);
		ImageProcessor.Result result = imageProcessor.process(upload);
		ProductImage image = imageRepository.findById(id).orElseGet(() -> new ProductImage(id));
		image.setData(result.jpeg());
		image.setContentType("image/jpeg");
		image.setWidth(result.width());
		image.setHeight(result.height());
		imageRepository.save(image);
		// version parameter so browsers fetch the new picture instead of a cached one
		product.setImageUrl("/api/products/" + id + "/image?v=" + System.currentTimeMillis());
		return product;
	}

	@Transactional
	public Product removeImage(Long id) {
		Product product = findById(id);
		imageRepository.findById(id).ifPresent(imageRepository::delete);
		product.setImageUrl(null);
		return product;
	}

	public ProductImage getImage(Long id) {
		return imageRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " has no image"));
	}
}
