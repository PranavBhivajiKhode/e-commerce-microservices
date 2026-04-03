package com.pranav.coupon_service.proxy;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.pranav.coupon_service.dto.response.CategoryResponse;

@FeignClient(name = "product-category-service", path = "api/categories")
public interface CategoryServiceProxy {
	
	@GetMapping("/{id}")
	CategoryResponse getCategoryById(@PathVariable("id") Long id);
	
	@PostMapping("/bulk")
    List<CategoryResponse> getCategoriesByIds(@RequestBody List<Long> ids);
}
