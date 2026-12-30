package com.shopease.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.shopease.dto.CartItemResponseDTO;
import com.shopease.dto.CartResponseDTO;
import com.shopease.model.Cart;
import com.shopease.model.CartItem;
import com.shopease.model.Product;
import com.shopease.model.User;
import com.shopease.repo.CartItemRepository;
import com.shopease.repo.CartRepository;
import com.shopease.repo.ProductRepository;
import com.shopease.repo.UserRepository;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    public CartResponseDTO addToCart(String email, Long productId, int quantity) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock");
        }

        Cart cart = cartRepository.findByUserId(user.getId());

        if (cart == null) {
            cart = new Cart();
            cart.setUser(user);
            cart = cartRepository.save(cart);
        }

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId);

        if (cartItem != null) {
            int newQuantity = cartItem.getQuantity() + quantity;

            if (newQuantity > product.getQuantity()) {
                throw new RuntimeException("Insufficient stock");
            }

            cartItem.setQuantity(newQuantity);
        } else {
            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
        }

        cartItemRepository.save(cartItem);

        return getCart(email);
    }

    @Override
    public CartResponseDTO getCart(String email) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Cart cart = cartRepository.findByUserId(user.getId());

        if (cart == null) {
            throw new RuntimeException("Cart not found");
        }

        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());

        List<CartItemResponseDTO> itemDTOs = new ArrayList<>();

        double totalPrice = 0;

        for (CartItem item : cartItems) {

            CartItemResponseDTO dto = new CartItemResponseDTO();

            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setPrice(item.getProduct().getPrice());
            dto.setQuantity(item.getQuantity());

            double subtotal = item.getProduct().getPrice() * item.getQuantity();

            dto.setSubtotal(subtotal);

            totalPrice += subtotal;

            itemDTOs.add(dto);
        }

        CartResponseDTO response = new CartResponseDTO();

        response.setCartId(cart.getId());
        response.setItems(itemDTOs);
        response.setTotalPrice(totalPrice);

        return response;
    }

    @Override
    public CartResponseDTO updateCartItem(String email, Long productId, int quantity) {

        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Cart cart = cartRepository.findByUserId(user.getId());

        if (cart == null) {
            throw new RuntimeException("Cart not found");
        }

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId);

        if (cartItem == null) {
            throw new RuntimeException("Product not found in cart");
        }

        Product product = cartItem.getProduct();

        if (quantity > product.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        cartItem.setQuantity(quantity);

        cartItemRepository.save(cartItem);

        return getCart(email);
    }

    @Override
    public CartResponseDTO removeCartItem(String email, Long productId) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Cart cart = cartRepository.findByUserId(user.getId());

        if (cart == null) {
            throw new RuntimeException("Cart not found");
        }

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId);

        if (cartItem == null) {
            throw new RuntimeException("Product not found in cart");
        }

        cartItemRepository.delete(cartItem);

        return getCart(email);
    }

    @Override
    public CartResponseDTO clearCart(String email) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Cart cart = cartRepository.findByUserId(user.getId());

        if (cart == null) {
            throw new RuntimeException("Cart not found");
        }

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        cartItemRepository.deleteAll(cartItems);

        return getCart(email);
    }
}