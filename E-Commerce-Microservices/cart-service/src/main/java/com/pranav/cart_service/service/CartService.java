package com.pranav.cart_service.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.pranav.cart_service.dto.CheckoutItem;
import com.pranav.cart_service.dto.Coupon;
import com.pranav.cart_service.dto.Product;
import com.pranav.cart_service.dto.request.AddToCartRequest;
import com.pranav.cart_service.dto.request.UpdateCartRequest;
import com.pranav.cart_service.dto.response.CheckoutResponse;
import com.pranav.cart_service.dto.response.StockResponse;
import com.pranav.cart_service.entity.Cart;
import com.pranav.cart_service.entity.CartItem;
import com.pranav.cart_service.exception.ResourceNotFoundException;
import com.pranav.cart_service.proxy.CouponServiceProxy;
import com.pranav.cart_service.proxy.ProductServiceProxy;
import com.pranav.cart_service.proxy.UserServiceProxy;
import com.pranav.cart_service.repository.CartItemRepository;
import com.pranav.cart_service.repository.CartRepository;

@Service
public class CartService {

	private CartRepository cartRepository;
	private CartItemRepository cartItemRepository;
	private UserServiceProxy userServiceProxy;
	private CouponServiceProxy couponServiceProxy;
	private ProductServiceProxy productServiceProxy;

	public CartService(CartRepository cartRepository, UserServiceProxy userServiceProxy,
			CartItemRepository cartItemRepository, CouponServiceProxy couponServiceProxy,
			ProductServiceProxy productServiceProxy) {
		this.cartRepository = cartRepository;
		this.cartItemRepository = cartItemRepository;
		this.userServiceProxy = userServiceProxy;
		this.couponServiceProxy = couponServiceProxy;
		this.productServiceProxy = productServiceProxy;
	}

	public Cart getOrCreateCart(Long userId) {

		Boolean existsByUserId = userServiceProxy.existsById(userId);

		if (!existsByUserId) {
			throw new ResourceNotFoundException("User not found");
		}

		Optional<Cart> cart = cartRepository.findByUserId(userId);

		if (cart.isEmpty()) {
			Cart newCart = new Cart();
			newCart.setUserId(userId);
			newCart.setTotalAmount(0.0);
			newCart.setCreatedAt(LocalDateTime.now());
			newCart.setUpdatedAt(LocalDateTime.now());

			Cart savedCart = cartRepository.save(newCart);

			return savedCart;

		} else {

			Cart existingCart = cart.get();
			return existingCart;
		}

	}

	public Cart addProductToCart(AddToCartRequest request, Long userId) {

		if (request.getQuantity() <= 0) {
			throw new RuntimeException("Quantity must be greater than zero");
		}

		Cart cart = getOrCreateCart(userId);

		Product product = productServiceProxy.getProductById(request.getProductId());

		if (product == null) {
			new ResourceNotFoundException("Product not found");
		}

		CartItem existingItem = cart.getCartItems().stream().filter(item -> item.getProductId().equals(product.getId()))
				.findFirst().orElse(null);

		if (existingItem != null) {

			int newQuantity = existingItem.getQuantity() + request.getQuantity();

			if (newQuantity > product.getQuantityAvailable()) {

				throw new RuntimeException("Not enough stock available");
			}

			existingItem.setQuantity(newQuantity);

			existingItem = cartItemRepository.save(existingItem);

		} else {

			if (request.getQuantity() > product.getQuantityAvailable()) {

				throw new RuntimeException("Not enough stock available");
			}

			CartItem cartItem = new CartItem();
			cartItem.setCart(cart);
			cartItem.setProductId(product.getId());
			cartItem.setQuantity(request.getQuantity());
			cartItem.setPriceAtTime(product.getPrice());

			cartItem = cartItemRepository.save(cartItem);

			cart.getCartItems().add(cartItem);
		}

		validateAppliedCoupon(cart);
		updateCartTotal(cart);

		return cartRepository.save(cart);
	}

	public Cart updateCartItem(UpdateCartRequest request, Long userId) {

	    // ✅ Validate quantity
	    if (request.getQuantity() < 0) {
	        throw new RuntimeException("Quantity cannot be negative");
	    }

	    // ✅ Get cart
	    Cart cart = getOrCreateCart(userId);

	    if (cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
	        throw new RuntimeException("Cart is empty");
	    }

	    // ✅ Find cart item (FIXED: equals instead of ==)
	    CartItem cartItem = cart.getCartItems().stream()
	            .filter(item -> request.getProductId().equals(item.getProductId()))
	            .findFirst()
	            .orElseThrow(() -> new ResourceNotFoundException("Product not found in cart"));

	    // ✅ Fetch product from product service
	    Product product = productServiceProxy.getProductById(cartItem.getProductId());

	    if (product == null) {
	        throw new RuntimeException("Product not found in product service");
	    }

	    // ✅ Check stock availability
	    if (request.getQuantity() > product.getQuantityAvailable()) {
	        throw new RuntimeException("Requested quantity exceeds stock");
	    }

	    // ✅ Update or remove item
	    if (request.getQuantity() == 0) {
	        cart.getCartItems().remove(cartItem);
	    } else {
	        cartItem.setQuantity(request.getQuantity());
	    }

	    // ✅ Validate coupon after cart update
	    validateAppliedCoupon(cart);

	    // ✅ Recalculate total
	    updateCartTotal(cart);

	    // ✅ Save cart
	    return cartRepository.save(cart);
	}

	private void updateCartTotal(Cart cart) {

		double total = 0.0;

		Coupon coupon = null;

		if (cart.getCouponId() != null) {
			coupon = couponServiceProxy.getCouponById(cart.getCouponId());
		}

		List<Long> productIds = cart.getCartItems().stream().map(CartItem::getProductId).toList();

		Map<Long, Long> productCategoryMap = productServiceProxy.getCategoryIds(productIds);

		for (CartItem item : cart.getCartItems()) {

			double itemTotal = item.getPriceAtTime() * item.getQuantity();

			if (coupon != null && productCategoryMap.get(item.getProductId()).equals(coupon.getCategoryId())) {

				double discount = itemTotal * coupon.getDiscountPercentage() / 100;

				itemTotal -= discount;
			}

			total += itemTotal;
		}

		cart.setTotalAmount(total);
		cart.setUpdatedAt(java.time.LocalDateTime.now());
	}

	private double calculateCartSubtotal(Cart cart) {
		if (cart == null || cart.getCartItems() == null)
			return 0.0;
		double subtotal = 0.0;
		for (CartItem item : cart.getCartItems()) {
			subtotal += (item.getPriceAtTime() != null ? item.getPriceAtTime() : 0.0)
					* (item.getQuantity() != null ? item.getQuantity() : 0);
		}
		return subtotal;
	}

	public Cart removeItemFromCart(Long productId, Long userId) {

		Cart cart = getOrCreateCart(userId);

		CartItem cartItem = cart.getCartItems().stream().filter(item -> item.getProductId().equals(productId))
				.findFirst().orElseThrow(() -> new ResourceNotFoundException("Product not found in cart"));

		cart.getCartItems().remove(cartItem);

		updateCartTotal(cart);

		return cartRepository.save(cart);
	}

	public Cart applyCoupon(String couponCode, long userId) {

		Cart cart = getOrCreateCart(userId);

		Coupon coupon = couponServiceProxy.getCouponByCode(couponCode);

		if (!coupon.isActive()) {
			throw new RuntimeException("Coupon is inactive");
		}

		if (coupon.getExpiryDate().isBefore(java.time.LocalDate.now())) {

			throw new RuntimeException("Coupon expired");
		}

		double subtotal = calculateCartSubtotal(cart);
		double minOrder = coupon.getMinOrderAmount() != null ? coupon.getMinOrderAmount() : 0.0;
		if (subtotal < minOrder) {
			throw new RuntimeException("Minimum order amount is ₹" + minOrder);
		}

		cart.setCouponId(coupon.getId());

		validateAppliedCoupon(cart);
		updateCartTotal(cart);

		return cartRepository.save(cart);
	}

	public Cart removeCoupon(Long userId) {

		Cart cart = getOrCreateCart(userId);

		if (cart.getCouponId() == null) {
			throw new RuntimeException("No coupon applied");
		}

		cart.setCouponId(null);

		updateCartTotal(cart);

		return cartRepository.save(cart);
	}

	private void validateAppliedCoupon(Cart cart) {

		if (cart.getCouponId() == null)
			return;

		final Coupon coupon = couponServiceProxy.getCouponById(cart.getCouponId());

		if (coupon == null)
			return;

		List<Long> productIds = cart.getCartItems().stream().map(CartItem::getProductId).toList();

		Map<Long, Long> productCategoryMap = productServiceProxy.getCategoryIds(productIds);

		boolean categoryExists = cart.getCartItems().stream()
				.anyMatch(item -> productCategoryMap.get(item.getProductId()).equals(coupon.getCategoryId()));

		double subtotal = calculateCartSubtotal(cart);
		double minOrder = coupon.getMinOrderAmount() != null ? coupon.getMinOrderAmount() : 0.0;

		if (!categoryExists || subtotal < minOrder) {
			cart.setCouponId(null);
		}
	}

	public CheckoutResponse checkout(Long userId) {

		Cart cart = getOrCreateCart(userId);

		if (cart.getCartItems().isEmpty()) {
			throw new RuntimeException("Cart is empty");
		}

		List<Long> productIds = cart.getCartItems().stream().map(CartItem::getProductId).toList();

		List<StockResponse> stockList = productServiceProxy.getStockForProducts(productIds);

		Map<Long, StockResponse> stockMap = stockList.stream()
				.collect(Collectors.toMap(StockResponse::getProductId, s -> s));

		for (CartItem item : cart.getCartItems()) {

			StockResponse stock = stockMap.get(item.getProductId());

			if (stock == null) {
				throw new RuntimeException("Product not found: " + item.getProductId());
			}

			if (item.getQuantity() > stock.getQuantityAvailable()) {
				throw new RuntimeException("Insufficient stock for product: " + stock.getProductName());
			}
		}

		CheckoutResponse response = new CheckoutResponse();

		List<CheckoutItem> items = cart.getCartItems().stream().map(item -> {

			StockResponse stock = stockMap.get(item.getProductId());

			CheckoutItem dto = new CheckoutItem();

			dto.setProductName(stock.getProductName()); // from product-service
			dto.setQuantity(item.getQuantity());
			dto.setPrice(item.getPriceAtTime());
			dto.setSubtotal(item.getPriceAtTime() * item.getQuantity());

			return dto;

		}).toList();

		response.setItems(items);

		if (cart.getCouponId() != null) {
			Coupon coupon = couponServiceProxy.getCouponById(cart.getCouponId());
			response.setAppliedCoupon(coupon.getCode());
		}

		response.setTotalAmount(cart.getTotalAmount());

		return response;
	}
}