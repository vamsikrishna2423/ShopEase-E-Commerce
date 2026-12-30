package com.shopease.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopease.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
	CartItem findByCartIdAndProductId(Long cartId, Long productId);

	List<CartItem> findByCartId(Long cartId);
}