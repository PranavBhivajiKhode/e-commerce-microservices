package com.pranav.coupon_service.service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.pranav.coupon_service.dto.request.ApplicableCouponsRequest;
import com.pranav.coupon_service.dto.request.CouponRequest;
import com.pranav.coupon_service.dto.request.UpdateCouponRequest;
import com.pranav.coupon_service.dto.response.CategoryResponse;
import com.pranav.coupon_service.dto.response.CouponResponse;
import com.pranav.coupon_service.entity.Coupon;
import com.pranav.coupon_service.exception.ResourceNotFoundException;
import com.pranav.coupon_service.proxy.CategoryServiceProxy;
import com.pranav.coupon_service.repository.CouponRepository;

@Service
public class CouponService {

	private final CouponRepository couponRepository;
	private final CategoryServiceProxy categoryServiceProxy;
	
	public CouponService(CouponRepository couponRepository, CategoryServiceProxy categoryServiceProxy) {
		this.couponRepository = couponRepository;
		this.categoryServiceProxy = categoryServiceProxy;
	}

	public CouponResponse createCoupon(CouponRequest request) {

		CategoryResponse category = categoryServiceProxy.getCategoryById(request.getCategoryId());

		if(category == null) {
			throw new ResourceNotFoundException("Category not found");
		}
		
		Coupon coupon = new Coupon();
		coupon.setCode(request.getCode());
		coupon.setDiscountPercentage(request.getDiscountPercentage());
		coupon.setMinOrderAmount(request.getMinOrderAmount());
		coupon.setExpiryDate(request.getExpiryDate());
		coupon.setActive(true);
		coupon.setCategoryId(category.getId());

		Coupon saved = couponRepository.save(coupon);

		return mapToResponse(saved, category.getName());
	}

	public List<CouponResponse> getAllCoupons() {

	    List<Coupon> coupons = couponRepository.findAll();

	    // Extract unique category IDs
	    List<Long> categoryIds = coupons.stream()
	            .map(Coupon::getCategoryId)
	            .distinct()
	            .toList();

	    // Call Category Service once
	    List<CategoryResponse> categories = categoryServiceProxy.getCategoriesByIds(categoryIds);

	    // Convert list to Map (id -> name)
	    Map<Long, String> categoryMap = categories.stream()
	            .collect(Collectors.toMap(CategoryResponse::getId, CategoryResponse::getName));

	    // Map coupons to response
	    return coupons.stream()
	            .map(coupon -> mapToResponse(
	                    coupon,
	                    categoryMap.get(coupon.getCategoryId())
	            ))
	            .toList();
	}

	public List<CouponResponse> getApplicableCoupons(ApplicableCouponsRequest request) {

	    List<Long> categoryIds = request != null ? request.getCategories() : null;

	    if (categoryIds == null || categoryIds.isEmpty()) {
	        return Collections.emptyList();
	    }

	    LocalDate today = LocalDate.now();

	    List<Coupon> coupons = couponRepository
	            .findByCategoryIdInAndActiveTrueAndExpiryDateGreaterThanEqual(categoryIds, today);

	    if (coupons.isEmpty()) {
	        return Collections.emptyList();
	    }

	    // Extract unique category IDs
	    List<Long> uniqueCategoryIds = coupons.stream()
	            .map(Coupon::getCategoryId)
	            .distinct()
	            .toList();

	    // Fetch category details in one call
	    List<CategoryResponse> categories = categoryServiceProxy.getCategoriesByIds(uniqueCategoryIds);

	    // Convert to Map (id -> name)
	    Map<Long, String> categoryMap = categories.stream()
	            .collect(Collectors.toMap(CategoryResponse::getId, CategoryResponse::getName));

	    // Map response
	    return coupons.stream()
	            .map(coupon -> mapToResponse(
	                    coupon,
	                    categoryMap.getOrDefault(coupon.getCategoryId(), "Unknown")
	            ))
	            .toList();
	}

	public CouponResponse updateCoupon(Long id, UpdateCouponRequest request) {

	    Coupon coupon = couponRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));

	    if (request.getDiscountPercentage() != null) {
	        coupon.setDiscountPercentage(request.getDiscountPercentage());
	    }

	    if (request.getMinOrderAmount() != null) {
	        coupon.setMinOrderAmount(request.getMinOrderAmount());
	    }

	    if (request.getActive() != null) {
	        coupon.setActive(request.getActive());
	    }

	    Coupon saved = couponRepository.save(coupon);

	    // Fetch category name from Category Service
	    CategoryResponse category = categoryServiceProxy.getCategoryById(saved.getCategoryId());

	    return mapToResponse(
	            saved,
	            category != null ? category.getName() : "Unknown"
	    );
	}

	public void deleteCoupon(Long id) {

		Coupon coupon = couponRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id: " + id));

		couponRepository.delete(coupon);
	}

	
	
	private CouponResponse mapToResponse(Coupon coupon, String categoryName) {

		CouponResponse response = new CouponResponse();

		response.setId(coupon.getId());
		response.setCode(coupon.getCode());
		response.setDiscountPercentage(coupon.getDiscountPercentage());
		response.setMinOrderAmount(coupon.getMinOrderAmount());
		response.setExpiryDate(coupon.getExpiryDate());
		response.setActive(coupon.isActive());
		response.setCategoryName(categoryName);

		return response;
	}

	public Coupon findCouponById(Long id) {
	    return couponRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Coupon not found with id: " + id));
	}

	public Coupon findCouponByCode(String code) {
		Optional<Coupon> coupon = couponRepository.findByCode(code);
		if(!coupon.isPresent()) {
			throw new ResourceNotFoundException("Coupon with code " + code + " does not exists!");
		}
		return coupon.get();
	}

}
