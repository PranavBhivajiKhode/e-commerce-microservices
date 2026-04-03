package com.pranav.product_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pranav.product_service.dto.request.CategoryRequest;
import com.pranav.product_service.dto.response.CategoryResponse;
import com.pranav.product_service.entity.Category;
import com.pranav.product_service.exception.ResourceNotFoundException;
import com.pranav.product_service.repository.CategoryRepository;

@Service
public class CategoryService {

	private CategoryRepository categoryRepository;

	public CategoryService(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

	public CategoryResponse createCategory(CategoryRequest request) {

		Category category = new Category();
		category.setName(request.getName());
		category.setDescription(request.getDescription());

		Category saved = categoryRepository.save(category);

		return mapToResponse(saved);
	}

	public List<CategoryResponse> getAllCategories() {

		return categoryRepository.findAll().stream().map(this::mapToResponse).toList();
	}

	public CategoryResponse updateCategory(Long id, CategoryRequest request) {

		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

		category.setName(request.getName());
		category.setDescription(request.getDescription());

		Category updated = categoryRepository.save(category);

		return mapToResponse(updated);
	}

	public void deleteCategory(Long id) {

		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

		categoryRepository.delete(category);
	}

	private CategoryResponse mapToResponse(Category category) {

		CategoryResponse response = new CategoryResponse();

		response.setId(category.getId());
		response.setName(category.getName());
		response.setDescription(category.getDescription());

		return response;
	}

	public Category findById(Long id) {
		Category category = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
		return category;
	}

	public List<Category> getCatgoriesByIds(List<Long> ids) {
		return categoryRepository.findAllById(ids);
	}
}