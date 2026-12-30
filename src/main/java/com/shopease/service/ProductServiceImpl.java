
package com.shopease.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shopease.model.Product;
import com.shopease.model.Category;
import com.shopease.repo.ProductRepository;
import com.shopease.dto.ProductResponseDTO;
import com.shopease.dto.ProductMapper;
import com.shopease.repo.CategoryRepository;
import com.shopease.repo.OrderItemRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.shopease.exception.ResourceNotFoundException;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductMapper productMapper,
            OrderItemRepository orderItemRepository) {

        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.categoryRepository = categoryRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    public ProductResponseDTO addProduct(Product product) {

        if (product.getCategory() != null) {
            Category category = categoryRepository
                    .findById(product.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));

            product.setCategory(category);
        }

        Product savedProduct = productRepository.save(product);

        return productMapper.toDTO(savedProduct);
    }

    @Override
    public List<ProductResponseDTO> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(productMapper::toDTO)
                .toList();
    }

    @Override
    public ProductResponseDTO getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        return productMapper.toDTO(product);
    }

    @Override
    public ProductResponseDTO updateProduct(Long id, Product product) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setQuantity(product.getQuantity());
        existingProduct.setImageUrl(product.getImageUrl());

        if (product.getCategory() != null) {
            Category category = categoryRepository
                    .findById(product.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));

            existingProduct.setCategory(category);
        }

        Product updatedProduct = productRepository.save(existingProduct);

        return productMapper.toDTO(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        boolean isOrdered = orderItemRepository.existsByProductId(id);

        if (isOrdered) {
            throw new IllegalStateException(
                    "Cannot delete this product because it is associated with existing orders. "
                    + "You can set its quantity to 0 instead."
            );
        }

        productRepository.delete(product);
    }

    @Override
    public List<ProductResponseDTO> searchProducts(String name) {

        List<Product> products =
                productRepository.findByNameContainingIgnoreCase(name);

        return products.stream()
                .map(product -> productMapper.toDTO(product))
                .toList();
    }

    @Override
    public List<ProductResponseDTO> getProductsByCategory(Long categoryId) {

        List<Product> products =
                productRepository.findByCategoryId(categoryId);

        return products.stream()
                .map(product -> productMapper.toDTO(product))
                .toList();
    }

    @Override
    public List<ProductResponseDTO> filterProductsByPrice(
            double minPrice, double maxPrice) {

        List<Product> products =
                productRepository.findByPriceBetween(minPrice, maxPrice);

        return products.stream()
                .map(product -> productMapper.toDTO(product))
                .toList();
    }

    @Override
    public List<ProductResponseDTO> sortProducts(
            String sortBy, String direction) {

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("desc")
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        Sort sort = Sort.by(sortDirection, sortBy);

        List<Product> products = productRepository.findAll(sort);

        return products.stream()
                .map(product -> productMapper.toDTO(product))
                .toList();
    }

    @Override
    public Page<ProductResponseDTO> getProductsWithPagination(
            int page, int size) {

        Page<Product> products =
                productRepository.findAll(PageRequest.of(page, size));

        return products.map(product -> productMapper.toDTO(product));
    }
}
