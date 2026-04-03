package com.pranav.coupon_service.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotNull;

/**
 * Request body for fetching coupons applicable to given category IDs. Example:
 * { "categories": [1, 3, 5] }
 */
public class ApplicableCouponsRequest {

	@NotNull
	private List<Long> categories;

	public ApplicableCouponsRequest() {
	}

	public List<Long> getCategories() {
		return categories;
	}

	public void setCategories(List<Long> categories) {
		this.categories = categories;
	}
}
