package com.pranav.coupon_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pranav.coupon_service.dto.request.ApplicableCouponsRequest;
import com.pranav.coupon_service.dto.request.CouponRequest;
import com.pranav.coupon_service.dto.request.UpdateCouponRequest;
import com.pranav.coupon_service.dto.response.CouponResponse;
import com.pranav.coupon_service.entity.Coupon;
import com.pranav.coupon_service.service.CouponService;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {

	private CouponService couponService;

	public CouponController(CouponService couponService) {
		this.couponService = couponService;
	}

	@PostMapping
	public CouponResponse createCoupon(@RequestHeader("X-User-Role") String role, @RequestBody CouponRequest request) {

		if (!"ADMIN".equals(role)) {
			throw new RuntimeException("Access Denied: Admin only");
		}

		return couponService.createCoupon(request);
	}

	@GetMapping
	public List<CouponResponse> getCoupons() {
		return couponService.getAllCoupons();
	}
	
	@GetMapping("/{id}")
	public Coupon getCouponById(@PathVariable("id") Long id) {
		return couponService.findCouponById(id);
	}

	@PostMapping("/applicable")
	public List<CouponResponse> getApplicableCoupons(@RequestBody ApplicableCouponsRequest request) {
		return couponService.getApplicableCoupons(request);
	}

	@PutMapping("/{id}")
	public CouponResponse updateCoupon(@RequestHeader("X-User-Role") String role, @PathVariable Long id,
			@RequestBody UpdateCouponRequest request) {

		if (!"ADMIN".equals(role)) {
			throw new RuntimeException("Access Denied: Admin only");
		}

		return couponService.updateCoupon(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteCoupon(@RequestHeader("X-User-Role") String role, @PathVariable Long id) {

		if (!"ADMIN".equals(role)) {
			throw new RuntimeException("Access Denied: Admin only");
		}

		couponService.deleteCoupon(id);

		return ResponseEntity.ok("Coupon deleted successfully");
	}
	
	@GetMapping("/coupon-code/{code}")
	public Coupon getCouponByCode(@PathVariable String code) {
		return couponService.findCouponByCode(code);
	}
}