package com.farm2home.order.entity;

import java.util.Map;
import java.util.Set;

/**
 * Order life cycle:  PENDING -> APPROVED -> SHIPPED -> DELIVERED
 * The admin can cancel (reject) while PENDING or APPROVED; stock is then returned.
 */
public enum OrderStatus {
	PENDING,
	APPROVED,
	SHIPPED,
	DELIVERED,
	CANCELLED;

	private static final Map<OrderStatus, Set<OrderStatus>> NEXT = Map.of(
			PENDING, Set.of(APPROVED, CANCELLED),
			APPROVED, Set.of(SHIPPED, CANCELLED),
			SHIPPED, Set.of(DELIVERED),
			DELIVERED, Set.of(),
			CANCELLED, Set.of());

	public boolean canMoveTo(OrderStatus next) {
		return NEXT.get(this).contains(next);
	}
}
