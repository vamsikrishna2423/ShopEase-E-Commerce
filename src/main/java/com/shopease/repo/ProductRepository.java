package com.shopease.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopease.model.Product;

import org.springframework.data.domain.Sort;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByCategoryId(Long categoryId);
    List<Product> findByPriceBetween(double minPrice, double maxPrice);
    Page<Product> findAll(Pageable pageable);
}