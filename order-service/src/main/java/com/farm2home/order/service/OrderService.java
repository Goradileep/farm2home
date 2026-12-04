package com.farm2home.order.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.farm2home.order.client.DeliveryClient;
import com.farm2home.order.client.DeliveryClient.DeliveryRequest;
import com.farm2home.order.client.ProductClient;
import com.farm2home.order.client.ProductClient.ProductDto;
import com.farm2home.order.dto.OrderRequest;
import com.farm2home.order.entity.CustomerOrder;
import com.farm2home.order.entity.OrderItem;
import com.farm2home.order.entity.OrderStatus;
import com.farm2home.order.repository.OrderRepository;

import feign.FeignException;

@Service
public class OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);

	private final OrderRepository repository;
	private final ProductClient productClient;
	private final DeliveryClient deliveryClient;

	public OrderService(OrderRepository repository, ProductClient productClient, DeliveryClient deliveryClient) {
		this.repository = repository;
		this.productClient = productClient;
		this.deliveryClient = deliveryClient;
	}

	public List<CustomerOrder> findAll() {
		return repository.findAllByOrderByCreatedAtDesc();
	}

	public List<CustomerOrder> findByPhone(String phone) {
		return repository.findByPhoneOrderByCreatedAtDesc(phone);
	}

	public CustomerOrder findById(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order " + id + " not found"));
	}

	/**
	 * 1. Check every product and its stock in product-service.
	 * 2. Reserve the stock (product-service).
	 * 3. Save the order as PENDING - it waits for the admin's approval.
	 */
	public CustomerOrder placeOrder(OrderRequest request) {
		List<ProductDto> products = new ArrayList<>();
		for (OrderRequest.Item item : request.items()) {
			ProductDto product = productClient.getProduct(item.productId());
			if (product.stock() < item.quantity()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"Only " + product.stock() + " " + product.unit() + " of " + product.name() + " left");
			}
			products.add(product);
		}

		CustomerOrder order = new CustomerOrder();
		order.setCustomerName(request.customerName().trim());
		order.setPhone(request.phone().trim());
		order.setEmail(request.email().trim().toLowerCase());
		order.setAddressLine1(request.addressLine1().trim());
		order.setAddressLine2(request.addressLine2() == null ? null : request.addressLine2().trim());
		order.setCity(request.city().trim());
		order.setState(request.state().trim());
		order.setPincode(request.pincode().trim());
		for (int i = 0; i < products.size(); i++) {
			ProductDto product = products.get(i);
			int qty = request.items().get(i).quantity();
			productClient.reduceStock(product.id(), qty);
			order.addItem(new OrderItem(product.id(), product.name(), product.unit(), product.price(), qty));
		}
		order.setStatus(OrderStatus.PENDING);
		return repository.save(order); // cascades to order_items
	}

	/**
	 * Admin moves the order along: PENDING -> APPROVED -> SHIPPED -> DELIVERED, or CANCELLED.
	 * The other services are updated first; the order is only saved if they succeed.
	 */
	public CustomerOrder changeStatus(Long id, OrderStatus next) {
		CustomerOrder order = findById(id);
		OrderStatus current = order.getStatus();
		if (!current.canMoveTo(next)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Order #" + id + " is " + current + " and cannot be changed to " + next);
		}

		switch (next) {
			case APPROVED -> {
				var delivery = deliveryClient.createDelivery(new DeliveryRequest(order.getId(),
						order.getCustomerName(), order.getPhone(), order.getFullAddress()));
				order.setDeliveryId(delivery.id());
			}
			case SHIPPED, DELIVERED -> {
				if (order.getDeliveryId() != null) {
					deliveryClient.changeStatus(order.getDeliveryId(), next.name());
				}
			}
			case CANCELLED -> {
				if (order.getDeliveryId() != null) {
					deliveryClient.changeStatus(order.getDeliveryId(), next.name());
				}
				restoreStock(order);
			}
			default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported status " + next);
		}
		order.setStatus(next);
		return repository.save(order);
	}

	private void restoreStock(CustomerOrder order) {
		for (OrderItem item : order.getItems()) {
			try {
				productClient.restoreStock(item.getProductId(), item.getQuantity());
			} catch (FeignException.NotFound e) {
				log.warn("Product {} no longer exists - stock for order {} not restored", item.getProductId(),
						order.getId());
			}
		}
	}
}
