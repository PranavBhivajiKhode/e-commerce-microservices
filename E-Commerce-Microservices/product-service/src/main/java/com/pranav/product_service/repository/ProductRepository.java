package com.pranav.product_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pranav.product_service.entity.Product;


public interface ProductRepository extends JpaRepository<Product, Long> {
}