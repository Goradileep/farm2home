package com.farm2home.order.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body for POST /api/orders. */
public record OrderRequest(
		@NotBlank @Size(min = 2, max = 50) String customerName,
		@NotBlank @Pattern(regexp = "[6-9]\\d{9}", message = "must be a valid 10 digit mobile number") String phone,
		@NotBlank @Email(message = "must be a valid email address") @Size(max = 100) String email,
		@NotBlank(message = "(house / flat no. and street) is required") @Size(max = 150) String addressLine1,
		@Size(max = 150) String addressLine2,
		@NotBlank @Size(max = 60) String city,
		@NotBlank @Size(max = 60) String state,
		@NotBlank @Pattern(regexp = "[1-9]\\d{5}", message = "must be a valid 6 digit pincode") String pincode,
		@NotEmpty @Valid List<Item> items) {

	public record Item(@NotNull Long productId, @NotNull @Min(1) Integer quantity) {
	}

	public OrderRequest withPhone(String verifiedPhone) {
		return new OrderRequest(customerName, verifiedPhone, email, addressLine1, addressLine2, city, state, pincode, items);
	}
}
