package com.farm2home.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.farm2home.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findByCategoryIgnoreCaseOrderByNameAsc(String category);

	List<Product> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

	@Query("select distinct p.category from Product p order by p.category")
	List<String> findAllCategories();

	/** Atomic stock decrement - returns 0 rows if there is not enough stock. */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("update Product p set p.stock = p.stock - :qty where p.id = :id and p.stock >= :qty")
	int reduceStock(@Param("id") Long id, @Param("qty") int qty);

	/** Puts stock back when an order is cancelled. */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("update Product p set p.stock = p.stock + :qty where p.id = :id")
	int restoreStock(@Param("id") Long id, @Param("qty") int qty);
}
