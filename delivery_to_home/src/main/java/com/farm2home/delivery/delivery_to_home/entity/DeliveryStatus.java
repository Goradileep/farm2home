package com.farm2home.delivery.delivery_to_home.entity;

/**
 * Mirrors the order's status once the admin has approved it (a delivery is created on approval).
 * Changed only by order-service.
 */
public enum DeliveryStatus {
	APPROVED,
	SHIPPED,
	DELIVERED,
	CANCELLED
}
