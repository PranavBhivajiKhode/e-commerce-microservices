package com.pranav.cart_service.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pranav.cart_service.dto.Coupon;
import com.pranav.cart_service.dto.request.AddToCartRequest;
import com.pranav.cart_service.dto.request.ApplyCouponRequest;
import com.pranav.cart_service.dto.request.UpdateCartRequest;
import com.pranav.cart_service.dto.response.CartResponse;
import com.pranav.cart_service.dto.response.CheckoutResponse;
import com.pranav.cart_service.entity.Cart;
import com.pranav.cart_service.proxy.CouponServiceProxy;
import com.pranav.cart_service.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

	private CartService cartService;
	private CouponServiceProxy couponServiceProxy;

	public CartController(CartService cartService, CouponServiceProxy couponServiceProxy) {
		this.cartService = cartService;
		this.couponServiceProxy = couponServiceProxy;
	}

	@GetMapping
	public CartResponse getMyCart(@RequestHeader("X-User-Role") String role, @RequestHeader("X-User-Id") String userId) {

		System.out.println("Inside get my cart");
		if (!"USER".equals(role)) {
			throw new RuntimeException("Access Denied: USER only");
		}
		Cart cart = cartService.getOrCreateCart(Long.valueOf(userId));

		CartResponse cartResponse = new CartResponse();
		cartResponse.setId(cart.getId());
		cartResponse.setTotalAmount(cart.getTotalAmount());
		cartResponse.setCreatedAt(cart.getCreatedAt());
		cartResponse.setUpdatedAt(cart.getUpdatedAt());
		cartResponse.setCartItems(cart.getCartItems());

		Coupon coupon = null;

		System.out.println("Coupon ID: " + cart.getCouponId());
		if (cart.getCouponId() != null) {
		    coupon = couponServiceProxy.getCouponById(cart.getCouponId());
		}

		return cartResponse;
	}

	@PostMapping("/add")
	public Cart addToCart(@RequestHeader("X-User-Role") String role, @RequestBody AddToCartRequest request,
			@RequestHeader("X-User-Id") String userId) {

		if (!"USER".equals(role)) {
			throw new RuntimeException("Access Denied: USER only");
		}
		return cartService.addProductToCart(request, Long.valueOf(userId));
	}

	@PutMapping("/update")
	public Cart updateCart(@RequestHeader("X-User-Role") String role, @RequestBody UpdateCartRequest request,
			@RequestHeader("X-User-Id") String userId) {

		if (!"USER".equals(role)) {
			throw new RuntimeException("Access Denied: USER only");
		}
		return cartService.updateCartItem(request, Long.valueOf(userId));
	}

	@DeleteMapping("/remove/{productId}")
	public Cart removeItem(@RequestHeader("X-User-Role") String role, @RequestHeader("X-User-Id") String userId,
			@PathVariable Long productId) {

		return cartService.removeItemFromCart(productId, Long.valueOf(userId));
	}

	@PostMapping("/apply-coupon")
	public Cart applyCoupon(@RequestHeader("X-User-Role") String role, @RequestHeader("X-User-Id") String userId,
			@RequestBody ApplyCouponRequest request) {

		if (!"USER".equals(role)) {
			throw new RuntimeException("Access Denied: USER only");
		}
		return cartService.applyCoupon(request.getCouponCode(), Long.valueOf(userId));
	}

	@DeleteMapping("/remove-coupon")
	public Cart removeCoupon(@RequestHeader("X-User-Role") String role, @RequestHeader("X-User-Id") String userId) {
		if (!"USER".equals(role)) {
			throw new RuntimeException("Access Denied: USER only");
		}
		return cartService.removeCoupon(Long.valueOf(userId));
	}

	@GetMapping("/checkout")
	public CheckoutResponse checkout(@RequestHeader("X-User-Role") String role,
			@RequestHeader("X-User-Id") String userId) {
		if (!"USER".equals(role)) {
			throw new RuntimeException("Access Denied: USER only");
		}
		return cartService.checkout(Long.valueOf(userId));
	}
}