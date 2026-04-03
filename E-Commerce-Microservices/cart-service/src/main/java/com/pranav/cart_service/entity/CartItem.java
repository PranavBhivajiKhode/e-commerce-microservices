package com.pranav.cart_service.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;

@Entity
@Table(name = "cart_items")
public class CartItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@JsonBackReference
	@ManyToOne
	@JoinColumn(name = "cart_id")
	private Cart cart;

	private Long productId;

	private Integer quantity;

	private Double priceAtTime;

	public CartItem() {
	}

	// Getters & Setters

	public Long getId() {
		return id;
	}

	public Cart getCart() {
		return cart;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public Double getPriceAtTime() {
		return priceAtTime;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setCart(Cart cart) {
		this.cart = cart;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public void setPriceAtTime(Double priceAtTime) {
		this.priceAtTime = priceAtTime;
	}

	public Long getProductId() {
		return productId;
	}

	public void setProductId(Long productId) {
		this.productId = productId;
	}

}