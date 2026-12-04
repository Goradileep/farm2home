package com.farm2home.product.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "products")
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Column(nullable = false, length = 100)
	private String name;

	@NotBlank
	@Column(nullable = false, length = 50)
	private String category;

	@Column(length = 500)
	private String description;

	@NotNull
	@DecimalMin("0.0")
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;

	/** e.g. "kg", "dozen", "litre" */
	@NotBlank
	@Column(nullable = false, length = 20)
	private String unit;

	@NotNull
	@Min(0)
	@Column(nullable = false)
	private Integer stock;

	@Column(length = 100)
	private String farmerName;

	/** Set by the server when an image is uploaded, e.g. /api/products/5/image?v=1733291234 (null = no image). */
	@Column(length = 200)
	private String imageUrl;

	@CreationTimestamp
	@Column(updatable = false)
	private LocalDateTime createdAt;

	@UpdateTimestamp
	private LocalDateTime updatedAt;

	public Product() {
	}

	public Product(String name, String category, String description, BigDecimal price, String unit, Integer stock,
			String farmerName) {
		this.name = name;
		this.category = category;
		this.description = description;
		this.price = price;
		this.unit = unit;
		this.stock = stock;
		this.farmerName = farmerName;
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public BigDecimal getPrice() { return price; }
	public void setPrice(BigDecimal price) { this.price = price; }
	public String getUnit() { return unit; }
	public void setUnit(String unit) { this.unit = unit; }
	public Integer getStock() { return stock; }
	public void setStock(Integer stock) { this.stock = stock; }
	public String getFarmerName() { return farmerName; }
	public void setFarmerName(String farmerName) { this.farmerName = farmerName; }
	public String getImageUrl() { return imageUrl; }
	public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public LocalDateTime getUpdatedAt() { return updatedAt; }
}
