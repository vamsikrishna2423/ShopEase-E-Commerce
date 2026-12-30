package com.shopease.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductResponseDTO {

    private Long id;
    private String name;
    private String description;
    private double price;
    private int quantity;
    private String imageUrl;

    private CategoryResponseDTO category;
}
