package com.farm2home.delivery.delivery_to_home.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.farm2home.delivery.delivery_to_home.entity.Delivery;
import com.farm2home.delivery.delivery_to_home.entity.DeliveryStatus;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

	Optional<Delivery> findByOrderId(Long orderId);

	List<Delivery> findByStatusOrderByCreatedAtDesc(DeliveryStatus status);

	List<Delivery> findAllByOrderByCreatedAtDesc();
}
