package com.farm2home.order.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** "ORDER" is a reserved SQL word, so the entity is CustomerOrder mapped to table "orders". */
@Entity
@Table(name = "orders")
public class CustomerOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 50)
	private String customerName;

	@Column(nullable = false, length = 15)
	private String phone;

	@Column(nullable = false, length = 100)
	private String email;

	// ----- delivery address -----
	@Column(nullable = false, length = 150)
	private String addressLine1;

	@Column(length = 150)
	private String addressLine2;

	@Column(nullable = false, length = 60)
	private String city;

	@Column(nullable = false, length = 60)
	private String state;

	@Column(nullable = false, length = 6)
	private String pincode;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal totalAmount = BigDecimal.ZERO;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private OrderStatus status = OrderStatus.PENDING;

	/** Id of the delivery in delivery-service (created when the admin approves the order). */
	private Long deliveryId;

	@CreationTimestamp
	@Column(updatable = false)
	private LocalDateTime createdAt;

	@UpdateTimestamp
	private LocalDateTime updatedAt;

	/** Unidirectional one-to-many: Hibernate manages the order_id FK column on order_items. */
	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "order_id", nullable = false)
	private List<OrderItem> items = new ArrayList<>();

	public void addItem(OrderItem item) {
		items.add(item);
		totalAmount = totalAmount.add(item.getLineTotal());
	}

	/** Address in one line, e.g. for the delivery record (also returned in JSON as "fullAddress"). */
	public String getFullAddress() {
		return Stream.of(addressLine1, addressLine2, city, state + " - " + pincode)
				.filter(s -> s != null && !s.isBlank())
				.collect(Collectors.joining(", "));
	}

	public Long getId() { return id; }
	public String getCustomerName() { return customerName; }
	public void setCustomerName(String customerName) { this.customerName = customerName; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getAddressLine1() { return addressLine1; }
	public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }
	public String getAddressLine2() { return addressLine2; }
	public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }
	public String getCity() { return city; }
	public void setCity(String city) { this.city = city; }
	public String getState() { return state; }
	public void setState(String state) { this.state = state; }
	public String getPincode() { return pincode; }
	public void setPincode(String pincode) { this.pincode = pincode; }
	public BigDecimal getTotalAmount() { return totalAmount; }
	public OrderStatus getStatus() { return status; }
	public void setStatus(OrderStatus status) { this.status = status; }
	public Long getDeliveryId() { return deliveryId; }
	public void setDeliveryId(Long deliveryId) { this.deliveryId = deliveryId; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public LocalDateTime getUpdatedAt() { return updatedAt; }
	public List<OrderItem> getItems() { return items; }
}
