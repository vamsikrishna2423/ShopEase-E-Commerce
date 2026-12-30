package com.shopease.controller;

import java.util.List;


import org.springframework.web.bind.annotation.*;


import com.shopease.model.Product;
import com.shopease.service.ProductService;
import com.shopease.dto.ProductResponseDTO;
import org.springframework.data.domain.Page;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Add product
    @PostMapping
    public ProductResponseDTO addProduct(@Valid @RequestBody Product product) {
        return productService.addProduct(product);
    }

    // Get all products
    @GetMapping
    public List<ProductResponseDTO> getAllProducts() {
        return productService.getAllProducts();
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ProductResponseDTO getProductById(@Valid @PathVariable Long id) {
        return productService.getProductById(id);
    }

    // Update product
    @PutMapping("/{id}")
    public ProductResponseDTO updateProduct(
            @PathVariable Long id,
            @RequestBody Product product) {
        return productService.updateProduct(id, product);
    }

    // Delete product
    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    // Search products by name
    @GetMapping("/search")
    public List<ProductResponseDTO> searchProducts(
            @RequestParam String name) {
        return productService.searchProducts(name);
    }
    @GetMapping("/category/{categoryId}")
    public List<ProductResponseDTO> getProductsByCategory(
            @PathVariable Long categoryId) {

        return productService.getProductsByCategory(categoryId);
    }
    
    @GetMapping("/filter/price")
    public List<ProductResponseDTO> filterProductsByPrice(
            @RequestParam double minPrice,
            @RequestParam double maxPrice) {

        return productService.filterProductsByPrice(minPrice, maxPrice);
    }
    @GetMapping("/sort")
    public List<ProductResponseDTO> sortProducts(
            @RequestParam String sortBy,
            @RequestParam String direction) {

        return productService.sortProducts(sortBy, direction);
    }
    @GetMapping("/page")
    public Page<ProductResponseDTO> getProductsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size) {

        return productService.getProductsWithPagination(page, size);
    }
}