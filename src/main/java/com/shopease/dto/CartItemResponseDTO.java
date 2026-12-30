package com.shopease.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItemResponseDTO {

    private Long productId;
    private String productName;
    private double price;
    private int quantity;
    private double subtotal;
}