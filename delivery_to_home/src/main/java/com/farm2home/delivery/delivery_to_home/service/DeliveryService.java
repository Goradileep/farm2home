package com.farm2home.delivery.delivery_to_home.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.farm2home.delivery.delivery_to_home.dto.DeliveryUpdateRequest;
import com.farm2home.delivery.delivery_to_home.entity.Delivery;
import com.farm2home.delivery.delivery_to_home.entity.DeliveryStatus;
import com.farm2home.delivery.delivery_to_home.repository.DeliveryRepository;

@Service
@Transactional(readOnly = true)
public class DeliveryService {

	private final DeliveryRepository repository;

	public DeliveryService(DeliveryRepository repository) {
		this.repository = repository;
	}

	public List<Delivery> findAll(DeliveryStatus status) {
		return status == null ? repository.findAllByOrderByCreatedAtDesc()
				: repository.findByStatusOrderByCreatedAtDesc(status);
	}

	public Delivery findById(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Delivery " + id + " not found"));
	}

	public Delivery findByOrderId(Long orderId) {
		return repository.findByOrderId(orderId).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No delivery for order " + orderId));
	}

	/** Called by order-service when the admin approves an order. */
	@Transactional
	public Delivery create(Delivery delivery) {
		if (repository.findByOrderId(delivery.getOrderId()).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Delivery already exists for order " + delivery.getOrderId());
		}
		delivery.setId(null);
		delivery.setStatus(DeliveryStatus.APPROVED);
		if (delivery.getEstimatedDate() == null) {
			delivery.setEstimatedDate(LocalDate.now().plusDays(2));
		}
		return repository.save(delivery);
	}

	/** Called by order-service when the order moves to SHIPPED / DELIVERED / CANCELLED. */
	@Transactional
	public Delivery changeStatus(Long id, DeliveryStatus status) {
		Delivery delivery = findById(id);
		delivery.setStatus(status);
		if (status == DeliveryStatus.DELIVERED) {
			delivery.setEstimatedDate(LocalDate.now());
		}
		return delivery; // dirty checking flushes the change on commit
	}

	/** Admin: set the delivery agent and/or expected delivery date. */
	@Transactional
	public Delivery update(Long id, DeliveryUpdateRequest request) {
		Delivery delivery = findById(id);
		if (delivery.getStatus() == DeliveryStatus.DELIVERED || delivery.getStatus() == DeliveryStatus.CANCELLED) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Delivery is already " + delivery.getStatus() + " and cannot be changed");
		}
		if (request.agentName() != null && !request.agentName().isBlank()) {
			delivery.setAgentName(request.agentName().trim());
		}
		if (request.estimatedDate() != null) {
			if (request.estimatedDate().isBefore(LocalDate.now())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected date cannot be in the past");
			}
			delivery.setEstimatedDate(request.estimatedDate());
		}
		return delivery;
	}
}
