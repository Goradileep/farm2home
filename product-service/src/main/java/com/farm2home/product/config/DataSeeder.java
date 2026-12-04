package com.farm2home.product.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.farm2home.product.entity.Product;
import com.farm2home.product.repository.ProductRepository;

/** Inserts sample products the first time the service starts with an empty database. */
@Component
public class DataSeeder implements CommandLineRunner {

	private final ProductRepository repository;

	public DataSeeder(ProductRepository repository) {
		this.repository = repository;
	}

	@Override
	public void run(String... args) {
		if (repository.count() > 0) {
			return;
		}
		repository.saveAll(List.of(
				new Product("Tomatoes", "Vegetables", "Vine-ripened country tomatoes", new BigDecimal("40"), "kg", 120, "Ravi Farms"),
				new Product("Spinach", "Vegetables", "Fresh leafy spinach bunch, pesticide free", new BigDecimal("25"), "bunch", 80, "Green Valley"),
				new Product("Carrots", "Vegetables", "Crunchy orange carrots", new BigDecimal("55"), "kg", 90, "Ravi Farms"),
				new Product("Potatoes", "Vegetables", "Hill-grown potatoes", new BigDecimal("35"), "kg", 200, "Nilgiri Growers"),
				new Product("Alphonso Mangoes", "Fruits", "Sweet Alphonso mangoes", new BigDecimal("450"), "dozen", 40, "Konkan Orchards"),
				new Product("Bananas", "Fruits", "Robusta bananas", new BigDecimal("60"), "dozen", 150, "Green Valley"),
				new Product("Pomegranates", "Fruits", "Juicy red pomegranates", new BigDecimal("180"), "kg", 60, "Deccan Fruits"),
				new Product("Cow Milk", "Dairy", "Fresh A2 cow milk, delivered chilled", new BigDecimal("70"), "litre", 100, "Gokul Dairy"),
				new Product("Paneer", "Dairy", "Soft homemade paneer", new BigDecimal("400"), "kg", 30, "Gokul Dairy"),
				new Product("Desi Ghee", "Dairy", "Bilona-churned desi ghee", new BigDecimal("650"), "500 g", 25, "Gokul Dairy"),
				new Product("Basmati Rice", "Grains", "Aged long-grain basmati", new BigDecimal("120"), "kg", 300, "Punjab Fields"),
				new Product("Wild Honey", "Honey & Spices", "Raw forest honey", new BigDecimal("350"), "500 g", 45, "Western Ghats Co-op"),
				new Product("Turmeric Powder", "Honey & Spices", "Stone-ground turmeric", new BigDecimal("90"), "250 g", 70, "Erode Spices")));
	}
}
