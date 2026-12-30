package com.shopease.dto;

import org.springframework.stereotype.Component;

import com.shopease.model.Product;
import com.shopease.model.Category;

@Component
public class ProductMapper {

    public ProductResponseDTO toDTO(Product product) {

        ProductResponseDTO dto = new ProductResponseDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setImageUrl(product.getImageUrl());

        if (product.getCategory() != null) {

            CategoryResponseDTO categoryDTO = new CategoryResponseDTO();

            categoryDTO.setId(product.getCategory().getId());
            categoryDTO.setName(product.getCategory().getName());
            categoryDTO.setDescription(product.getCategory().getDescription());

            dto.setCategory(categoryDTO);
        }

        return dto;
    }
}
