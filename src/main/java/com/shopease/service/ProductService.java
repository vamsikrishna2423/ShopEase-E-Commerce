package com.shopease.service;

import java.util.List;


import com.shopease.model.Product;
import com.shopease.dto.ProductResponseDTO;

import org.springframework.data.domain.Page;


public interface ProductService {

	ProductResponseDTO addProduct(Product product);

    List<ProductResponseDTO> getAllProducts();

    ProductResponseDTO getProductById(Long id);

    ProductResponseDTO updateProduct(Long id, Product product);

    void deleteProduct(Long id);
    
    List<ProductResponseDTO> searchProducts(String name);
    
    List<ProductResponseDTO> getProductsByCategory(Long categoryId);
    
    List<ProductResponseDTO> filterProductsByPrice(
            double minPrice, double maxPrice);
    
    List<ProductResponseDTO> sortProducts(String sortBy, String direction);
    
    Page<ProductResponseDTO> getProductsWithPagination(int page, int size);
}