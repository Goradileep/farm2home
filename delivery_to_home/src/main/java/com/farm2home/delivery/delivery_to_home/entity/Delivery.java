package com.farm2home.delivery.delivery_to_home.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "deliveries")
public class Delivery {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Id of the order in order-service (no FK: each microservice owns its own database). */
	@NotNull
	@Column(nullable = false, unique = true)
	private Long orderId;

	@NotBlank
	@Column(nullable = false, length = 100)
	private String customerName;

	@NotBlank
	@Column(nullable = false, length = 15)
	private String phone;

	@NotBlank
	@Column(nullable = false, length = 300)
	private String address;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private DeliveryStatus status = DeliveryStatus.APPROVED;

	@Column(length = 100)
	private String agentName;

	private LocalDate estimatedDate;

	@CreationTimestamp
	@Column(updatable = false)
	private LocalDateTime createdAt;

	@UpdateTimestamp
	private LocalDateTime updatedAt;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Long getOrderId() { return orderId; }
	public void setOrderId(Long orderId) { this.orderId = orderId; }
	public String getCustomerName() { return customerName; }
	public void setCustomerName(String customerName) { this.customerName = customerName; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getAddress() { return address; }
	public void setAddress(String address) { this.address = address; }
	public DeliveryStatus getStatus() { return status; }
	public void setStatus(DeliveryStatus status) { this.status = status; }
	public String getAgentName() { return agentName; }
	public void setAgentName(String agentName) { this.agentName = agentName; }
	public LocalDate getEstimatedDate() { return estimatedDate; }
	public void setEstimatedDate(LocalDate estimatedDate) { this.estimatedDate = estimatedDate; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public LocalDateTime getUpdatedAt() { return updatedAt; }
}
