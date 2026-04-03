package com.pranav.cart_service.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.pranav.cart_service.dto.Coupon;
import com.pranav.cart_service.entity.CartItem;

public class CartResponse {
	private Long id;

	private Double totalAmount = 0.0;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	private List<CartItem> cartItems;

	private Coupon appliedCoupon;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(Double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public List<CartItem> getCartItems() {
		return cartItems;
	}

	public void setCartItems(List<CartItem> cartItems) {
		this.cartItems = cartItems;
	}

	public Coupon getAppliedCoupon() {
		return appliedCoupon;
	}

	public void setAppliedCoupon(Coupon appliedCoupon) {
		this.appliedCoupon = appliedCoupon;
	}

}
