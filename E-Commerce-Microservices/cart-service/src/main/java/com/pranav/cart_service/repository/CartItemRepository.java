package com.pranav.cart_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pranav.cart_service.entity.Cart;
import com.pranav.cart_service.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

	List<CartItem> findByCart(Cart cart);

	void deleteByCart(Cart cart);
}