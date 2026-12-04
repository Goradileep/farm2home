package com.farm2home.order.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * One line of an order. Product name/price are copied at order time so the order keeps its
 * history even if the product later changes (product data lives in another service's DB).
 */
@Entity
@Table(name = "order_items")
public class OrderItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long productId;

	@Column(nullable = false, length = 100)
	private String productName;

	@Column(nullable = false, length = 20)
	private String unit;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal unitPrice;

	@Column(nullable = false)
	private Integer quantity;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal lineTotal;

	public OrderItem() {
	}

	public OrderItem(Long productId, String productName, String unit, BigDecimal unitPrice, Integer quantity) {
		this.productId = productId;
		this.productName = productName;
		this.unit = unit;
		this.unitPrice = unitPrice;
		this.quantity = quantity;
		this.lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
	}

	public Long getId() { return id; }
	public Long getProductId() { return productId; }
	public String getProductName() { return productName; }
	public String getUnit() { return unit; }
	public BigDecimal getUnitPrice() { return unitPrice; }
	public Integer getQuantity() { return quantity; }
	public BigDecimal getLineTotal() { return lineTotal; }
}
