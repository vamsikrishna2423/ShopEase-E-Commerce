package com.shopease.controller;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import com.shopease.service.CartService;
import com.shopease.dto.CartResponseDTO;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }
    @PostMapping("/items")
    public CartResponseDTO addToCart(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam Long productId,
            @RequestParam int quantity) {

        String email = jwt.getSubject();

        return cartService.addToCart(email, productId, quantity);
    }
    
    @GetMapping
    public CartResponseDTO getCart(
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getSubject();

        return cartService.getCart(email);
    }
    @PutMapping("/items/{productId}")
    public CartResponseDTO updateCartItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long productId,
            @RequestParam int quantity) {

        String email = jwt.getSubject();

        return cartService.updateCartItem(email, productId, quantity);
    }
    @DeleteMapping("/items/{productId}")
    public CartResponseDTO removeCartItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long productId) {

        String email = jwt.getSubject();

        return cartService.removeCartItem(email, productId);
    }
    @DeleteMapping
    public CartResponseDTO clearCart(
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getSubject();

        return cartService.clearCart(email);
    }
}