package com.pranav.cart_service.proxy;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.pranav.cart_service.dto.Product;
import com.pranav.cart_service.dto.response.StockResponse;

@FeignClient(name = "product-category-service", path = "api/products")
public interface ProductServiceProxy {

	@GetMapping("/{id}")
	public Product getProductById(@PathVariable Long id);
	
	@PostMapping("/categories/by-product-ids")
	public Map<Long, Long> getCategoryIds(@RequestBody List<Long> productIds);
	
	@PostMapping("/stock")
	public List<StockResponse> getStockForProducts(@RequestBody List<Long> productIds);
}
