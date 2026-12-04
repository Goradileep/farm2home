package com.farm2home.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.farm2home.product.entity.ProductImage;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
}
