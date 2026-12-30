package com.shopease.service;

import java.util.List;

import com.shopease.dto.OrderResponseDTO;
import com.shopease.model.OrderStatus;
import com.shopease.model.PaymentMethod;

public interface OrderService {

	OrderResponseDTO placeOrder(String email, PaymentMethod paymentMethod);

    List<OrderResponseDTO> getMyOrders(String email);

    OrderResponseDTO getOrderById(String email, Long orderId);

    OrderResponseDTO updateOrderStatus(Long orderId, OrderStatus status);
    
    OrderResponseDTO makePayment(String email, Long orderId, boolean success);
    
    OrderResponseDTO cancelOrder(String email, Long orderId);
    
    List<OrderResponseDTO> getAllOrders();
}