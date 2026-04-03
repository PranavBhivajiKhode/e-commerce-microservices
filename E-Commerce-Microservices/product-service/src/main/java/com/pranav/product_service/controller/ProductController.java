package com.pranav.product_service.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pranav.product_service.dto.request.ProductRequest;
import com.pranav.product_service.dto.response.ProductResponse;
import com.pranav.product_service.dto.response.StockResponse;
import com.pranav.product_service.entity.Product;
import com.pranav.product_service.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@PostMapping(consumes = "multipart/form-data")
	public ProductResponse createProduct(@RequestHeader("X-User-Role") String role, @RequestParam String name,
			@RequestParam String description, @RequestParam Double price, @RequestParam Integer quantityAvailable,
			@RequestParam Long categoryId, @RequestParam(required = false) MultipartFile image) throws IOException {

		if (!"ADMIN".equals(role)) {
			throw new RuntimeException("Access Denied: Admin only");
		}

		String imageUrl = null;

		if (image != null && !image.isEmpty()) {
			String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
			Path uploadPath = Paths.get("uploads");
			if (!Files.exists(uploadPath)) {
				Files.createDirectories(uploadPath);
			}
			Files.write(uploadPath.resolve(fileName), image.getBytes());
			imageUrl = "/uploads/" + fileName;
		}

		ProductRequest request = new ProductRequest();
		request.setName(name);
		request.setDescription(description);
		request.setPrice(price);
		request.setQuantityAvailable(quantityAvailable);
		request.setCategoryId(categoryId);
		request.setImageUrl(imageUrl);

		return productService.createProduct(request);
	}

	@PutMapping(value = "/{id}", consumes = "multipart/form-data")
	public ProductResponse updateProduct(@RequestHeader("X-User-Role") String role, @PathVariable Long id,
			@RequestParam String name, @RequestParam String description, @RequestParam Double price,
			@RequestParam Integer quantityAvailable, @RequestParam Long categoryId,
			@RequestParam(required = false) MultipartFile image) throws IOException {

		if (!"ADMIN".equals(role)) {
			throw new RuntimeException("Access Denied: Admin only");
		}

		// First get existing product to preserve old image if no new one uploaded
		Product existing = productService.getProductById(id);
		String imageUrl = existing.getImageUrl(); // keep existing image by default

		if (image != null && !image.isEmpty()) {
			String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
			Path uploadPath = Paths.get("uploads");
			if (!Files.exists(uploadPath)) {
				Files.createDirectories(uploadPath);
			}
			Files.write(uploadPath.resolve(fileName), image.getBytes());
			imageUrl = "/uploads/" + fileName;
		}

		ProductRequest request = new ProductRequest();
		request.setName(name);
		request.setDescription(description);
		request.setPrice(price);
		request.setQuantityAvailable(quantityAvailable);
		request.setCategoryId(categoryId);
		request.setImageUrl(imageUrl);

		return productService.updateProduct(id, request);
	}

	@GetMapping
	public List<Product> getAllProducts() {
		return productService.getAllProducts();
	}

	@GetMapping("/{id}")
	public Product getProductById(@PathVariable Long id) {
		return productService.getProductById(id);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteProduct(@PathVariable Long id, @RequestHeader("X-User-Role") String role) {

		if (!"ADMIN".equals(role)) {
			throw new RuntimeException("Access Denied: Admin only");
		}

		productService.deleteProduct(id);
		return ResponseEntity.ok("Product deleted successfully");
	}
	
	@PostMapping("/categories/by-product-ids")
	public Map<Long, Long> getCategoryIds(@RequestBody List<Long> productIds) {

	    List<Product> products = productService.findAllById(productIds);

	    return products.stream()
	            .collect(Collectors.toMap(
	                    Product::getId,
	                    p -> p.getCategory().getId()
	            ));
	}
	
	@PostMapping("/stock")
	public List<StockResponse> getStockForProducts(@RequestBody List<Long> productIds) {

	    List<Product> products = productService.findAllById(productIds);

	    return products.stream()
	            .map(p -> new StockResponse(
	                    p.getId(),
	                    p.getName(),
	                    p.getQuantityAvailable()
	            ))
	            .toList();
	}

}