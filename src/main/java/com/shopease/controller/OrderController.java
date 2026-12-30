
package com.shopease.controller;

import java.util.List;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import com.shopease.service.OrderService;
import com.shopease.dto.OrderResponseDTO;
import com.shopease.model.OrderStatus;
import com.shopease.model.PaymentMethod;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public OrderResponseDTO placeOrder(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam PaymentMethod paymentMethod) {

        String email = jwt.getSubject();

        return orderService.placeOrder(email, paymentMethod);
    }

    @GetMapping
    public List<OrderResponseDTO> getMyOrders(
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getSubject();

        return orderService.getMyOrders(email);
    }

    // Admin: Get all customer orders
    @GetMapping("/admin/all")
    public List<OrderResponseDTO> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{orderId}")
    public OrderResponseDTO getOrderById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long orderId) {

        String email = jwt.getSubject();

        return orderService.getOrderById(email, orderId);
    }

    @PutMapping("/{orderId}/status")
    public OrderResponseDTO updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        return orderService.updateOrderStatus(orderId, status);
    }

    @PutMapping("/{orderId}/payment")
    public OrderResponseDTO makePayment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long orderId,
            @RequestParam boolean success) {

        String email = jwt.getSubject();

        return orderService.makePayment(email, orderId, success);
    }

    @PutMapping("/{orderId}/cancel")
    public OrderResponseDTO cancelOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long orderId) {

        String email = jwt.getSubject();

        return orderService.cancelOrder(email, orderId);
    }
}
