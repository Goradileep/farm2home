package com.farm2home.order.dto;

import com.farm2home.order.entity.OrderStatus;

import jakarta.validation.constraints.NotNull;

/** Body for PUT /api/orders/{id}/status (admin). */
public record StatusUpdateRequest(@NotNull OrderStatus status) {
}
