package com.shopease.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopease.dto.OrderItemResponseDTO;
import com.shopease.dto.OrderResponseDTO;
import com.shopease.model.Cart;
import com.shopease.model.CartItem;
import com.shopease.model.Order;
import com.shopease.model.OrderItem;
import com.shopease.model.OrderStatus;
import com.shopease.model.PaymentMethod;
import com.shopease.model.PaymentStatus;
import com.shopease.model.Product;
import com.shopease.model.User;
import com.shopease.repo.CartItemRepository;
import com.shopease.repo.CartRepository;
import com.shopease.repo.OrderItemRepository;
import com.shopease.repo.OrderRepository;
import com.shopease.repo.ProductRepository;
import com.shopease.repo.UserRepository;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    // Place Order
    @Override
    @Transactional
    public OrderResponseDTO placeOrder(String email, PaymentMethod paymentMethod) {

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

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double totalPrice = 0;

        for (CartItem item : cartItems) {

            Product product = item.getProduct();

            if (product.getQuantity() < item.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for " + product.getName());
            }

            totalPrice += product.getPrice() * item.getQuantity();
        }

        Order order = new Order();
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus(PaymentStatus.PENDING);

        order.setUser(user);
        order.setTotalPrice(totalPrice);
        order.setStatus(OrderStatus.PLACED);
        order.setOrderDate(LocalDateTime.now());

        order = orderRepository.save(order);

        List<OrderItemResponseDTO> itemDTOs = new ArrayList<>();

        for (CartItem cartItem : cartItems) {

            Product product = cartItem.getProduct();

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());

            orderItemRepository.save(orderItem);

            product.setQuantity(
                    product.getQuantity() - cartItem.getQuantity());

            productRepository.save(product);

            OrderItemResponseDTO dto = new OrderItemResponseDTO();

            dto.setProductId(product.getId());
            dto.setProductName(product.getName());
            dto.setQuantity(cartItem.getQuantity());
            dto.setPrice(product.getPrice());
            dto.setSubtotal(
                    product.getPrice() * cartItem.getQuantity());

            itemDTOs.add(dto);
        }

        cartItemRepository.deleteAll(cartItems);

        OrderResponseDTO response = new OrderResponseDTO();

        response.setOrderId(order.getId());
        response.setTotalPrice(order.getTotalPrice());
        response.setStatus(order.getStatus().name());
        response.setOrderDate(order.getOrderDate());
        response.setPaymentMethod(
                order.getPaymentMethod() != null
                ? order.getPaymentMethod().name() : null);

        response.setPaymentStatus(
                order.getPaymentStatus() != null
                ? order.getPaymentStatus().name() : null);
        response.setItems(itemDTOs);

        return response;
    }

    // Get Customer Order History

@Override
public List<OrderResponseDTO> getMyOrders(String email) {

    User user = userRepository.findByEmail(email);

    if (user == null) {
        throw new RuntimeException("User not found");
    }

    List<Order> orders =
            orderRepository.findByUserId(user.getId());

    List<OrderResponseDTO> responses = new ArrayList<>();

    for (Order order : orders) {

        List<OrderItem> orderItems =
                orderItemRepository.findByOrderId(order.getId());

        List<OrderItemResponseDTO> itemDTOs = new ArrayList<>();

        for (OrderItem item : orderItems) {

            OrderItemResponseDTO dto = new OrderItemResponseDTO();

            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setQuantity(item.getQuantity());
            dto.setPrice(item.getPrice());
            dto.setSubtotal(item.getPrice() * item.getQuantity());

            itemDTOs.add(dto);
        }

        OrderResponseDTO dto = new OrderResponseDTO();

        dto.setOrderId(order.getId());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setStatus(order.getStatus().name());
        dto.setOrderDate(order.getOrderDate());
        dto.setPaymentMethod(
                order.getPaymentMethod() != null
                ? order.getPaymentMethod().name() : null);

        dto.setPaymentStatus(
                order.getPaymentStatus() != null
                ? order.getPaymentStatus().name() : null);
        dto.setItems(itemDTOs);

        responses.add(dto);
        
    }

    return responses;
}

	@Override
	public List<OrderResponseDTO> getAllOrders() {
	
	    List<Order> orders = orderRepository.findAll();
	
	    List<OrderResponseDTO> responses = new ArrayList<>();
	
	    for (Order order : orders) {
	        responses.add(getOrderByIdForAdmin(order));
	    }
	
	    return responses;
	}



    // Get Specific Order
    @Override
    public OrderResponseDTO getOrderById(String email, Long orderId) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        List<OrderItem> orderItems =
                orderItemRepository.findByOrderId(order.getId());

        List<OrderItemResponseDTO> itemDTOs = new ArrayList<>();

        for (OrderItem item : orderItems) {

            OrderItemResponseDTO dto = new OrderItemResponseDTO();

            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setQuantity(item.getQuantity());
            dto.setPrice(item.getPrice());
            dto.setSubtotal(item.getPrice() * item.getQuantity());
            

            itemDTOs.add(dto);
        }

        OrderResponseDTO response = new OrderResponseDTO();

        response.setOrderId(order.getId());
        response.setTotalPrice(order.getTotalPrice());
        response.setStatus(order.getStatus().name());
        response.setOrderDate(order.getOrderDate());
        response.setPaymentMethod(
                order.getPaymentMethod() != null
                ? order.getPaymentMethod().name() : null);

        response.setPaymentStatus(
                order.getPaymentStatus() != null
                ? order.getPaymentStatus().name() : null);
        response.setItems(itemDTOs);

        return response;
    }

    // Update Order Status
    @Override
    @Transactional
    public OrderResponseDTO updateOrderStatus(
            Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        order.setStatus(status);

        orderRepository.save(order);

        return getOrderByIdForAdmin(order);
    }

    private OrderResponseDTO getOrderByIdForAdmin(Order order) {

        List<OrderItem> orderItems =
                orderItemRepository.findByOrderId(order.getId());

        List<OrderItemResponseDTO> itemDTOs = new ArrayList<>();

        for (OrderItem item : orderItems) {

            OrderItemResponseDTO dto = new OrderItemResponseDTO();

            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setQuantity(item.getQuantity());
            dto.setPrice(item.getPrice());
            dto.setSubtotal(item.getPrice() * item.getQuantity());

            itemDTOs.add(dto);
        }

        OrderResponseDTO response = new OrderResponseDTO();

        response.setOrderId(order.getId());
        response.setTotalPrice(order.getTotalPrice());
        response.setStatus(order.getStatus().name());
        response.setOrderDate(order.getOrderDate());
        response.setPaymentMethod(
                order.getPaymentMethod() != null
                ? order.getPaymentMethod().name() : null);

        response.setPaymentStatus(
                order.getPaymentStatus() != null
                ? order.getPaymentStatus().name() : null);
        response.setItems(itemDTOs);

        return response;
    }
    @Override
    @Transactional
    public OrderResponseDTO makePayment(String email, Long orderId, boolean success) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Verify order ownership
        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        // Only ONLINE orders can use mock online payment
        if (order.getPaymentMethod() != PaymentMethod.ONLINE) {
            throw new RuntimeException("This order does not use online payment");
        }

        // Prevent processing an already completed payment
        if (order.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException("Payment has already been processed");
        }

        if (success) {

            order.setPaymentStatus(PaymentStatus.SUCCESS);

        } else {

            order.setPaymentStatus(PaymentStatus.FAILED);

            order.setStatus(OrderStatus.CANCELLED);

            List<OrderItem> orderItems =
                    orderItemRepository.findByOrderId(orderId);

            for (OrderItem item : orderItems) {

                Product product = item.getProduct();

                product.setQuantity(
                        product.getQuantity() + item.getQuantity()
                );

                productRepository.save(product);
            }
        }

        orderRepository.save(order);

        return getOrderByIdForAdmin(order);


    }

@Override
@Transactional
public OrderResponseDTO cancelOrder(String email, Long orderId) {

    // Find customer
    User user = userRepository.findByEmail(email);

    if (user == null) {
        throw new RuntimeException("User not found");
    }

    // Find order
    Order order = orderRepository.findById(orderId)
            .orElseThrow(() ->
                    new RuntimeException("Order not found"));

    // Verify order ownership
    if (!order.getUser().getId().equals(user.getId())) {
        throw new RuntimeException("Access denied");
    }

    // Only PLACED orders can be cancelled
    if (order.getStatus() != OrderStatus.PLACED) {
        throw new RuntimeException(
                "Only placed orders can be cancelled");
    }

    // Paid online orders need a refund process,
    // which is not implemented in this project.
    if (order.getPaymentStatus() == PaymentStatus.SUCCESS) {
        throw new RuntimeException(
                "Paid online orders cannot be cancelled without a refund");
    }

    // Restore product stock
    List<OrderItem> orderItems =
            orderItemRepository.findByOrderId(orderId);

    for (OrderItem item : orderItems) {

        Product product = item.getProduct();

        product.setQuantity(
                product.getQuantity() + item.getQuantity());

        productRepository.save(product);
    }

    // Update order status
    order.setStatus(OrderStatus.CANCELLED);

    orderRepository.save(order);

    return getOrderByIdForAdmin(order);
}

 }

