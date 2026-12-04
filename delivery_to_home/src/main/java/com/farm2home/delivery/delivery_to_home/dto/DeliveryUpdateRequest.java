package com.farm2home.delivery.delivery_to_home.dto;

import java.time.LocalDate;

/** Body for PUT /api/deliveries/{id} (admin): delivery agent and expected date. Null fields are left unchanged. */
public record DeliveryUpdateRequest(String agentName, LocalDate estimatedDate) {
}
