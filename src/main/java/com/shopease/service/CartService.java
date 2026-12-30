package com.shopease.service;

import com.shopease.dto.CartResponseDTO;

public interface CartService {

    CartResponseDTO addToCart(String email, Long productId, int quantity);

    CartResponseDTO getCart(String email);

    CartResponseDTO updateCartItem(String email, Long productId, int quantity);

    CartResponseDTO removeCartItem(String email, Long productId);

    CartResponseDTO clearCart(String email);
}