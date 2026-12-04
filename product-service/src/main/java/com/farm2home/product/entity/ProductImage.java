package com.farm2home.product.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Product photo, kept in its own table so listing products never loads image bytes.
 * Shares its primary key with the product.
 */
@Entity
@Table(name = "product_images")
public class ProductImage {

	@Id
	private Long productId;

	/**
	 * Already processed JPEG. Plain byte[] (no @Lob) maps to BYTEA on PostgreSQL, VARBINARY on H2 and
	 * MEDIUMBLOB/LONGBLOB on MySQL. (@Lob would use PostgreSQL "large objects" that leak when replaced.)
	 */
	@Column(nullable = false, length = 10 * 1024 * 1024)
	private byte[] data;

	@Column(nullable = false, length = 30)
	private String contentType;

	private int width;

	private int height;

	@UpdateTimestamp
	private LocalDateTime updatedAt;

	protected ProductImage() {
	}

	public ProductImage(Long productId) {
		this.productId = productId;
	}

	public Long getProductId() { return productId; }
	public byte[] getData() { return data; }
	public void setData(byte[] data) { this.data = data; }
	public String getContentType() { return contentType; }
	public void setContentType(String contentType) { this.contentType = contentType; }
	public int getWidth() { return width; }
	public void setWidth(int width) { this.width = width; }
	public int getHeight() { return height; }
	public void setHeight(int height) { this.height = height; }
	public LocalDateTime getUpdatedAt() { return updatedAt; }
}
