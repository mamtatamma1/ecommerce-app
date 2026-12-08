package com.ecommerce.order.service;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.order.dto.OrderItemResponse;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.OrderStatusRequest;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderItem;
import com.ecommerce.order.model.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse placeOrder(@Valid OrderRequest request) {
        Order order = new Order();

        order.setOrderNumber("ORD-" + UUID.randomUUID());  // ORD-86974
        order.setOrderDate(LocalDateTime.now());  // current time
        order.setStatus(OrderStatus.PENDING); // status

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Product not found with id: "
                                    + itemRequest.getProductId()));

            BigDecimal unitPrice =
                    BigDecimal.valueOf(product.getPrice());

            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(itemRequest.getQuantity())
            );

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setSubtotal(subtotal);

            order.addOrderItem(orderItem);

            totalAmount = totalAmount.add(subtotal);

        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        return toOrderResponse(savedOrder);

    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::toOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with id: " + id
                        )
                );

        return toOrderResponse(order);

    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found with id: " + id));

        OrderStatus currentStatus = order.getStatus();

        boolean validTransition =
                (currentStatus == OrderStatus.PENDING &&
                        (newStatus == OrderStatus.CONFIRMED ||
                                newStatus == OrderStatus.CANCELLED))
                        ||
                        (currentStatus == OrderStatus.CONFIRMED &&
                                newStatus == OrderStatus.COMPLETED);

        if (!validTransition) {
            throw new IllegalStateException(
                    "Cannot change order status from "
                            + currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);

        return toOrderResponse(updatedOrder);
    }

    private OrderResponse toOrderResponse(Order order) {

        List<OrderItemResponse> itemResponses =
                order.getOrderItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.getId(),
                                item.getProduct().getId(),
                                item.getProduct().getName(),
                                item.getQuantity(),
                                item.getUnitPrice(),
                                item.getSubtotal()
                        ))
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getOrderDate(),
                order.getTotalAmount(),
                order.getStatus(),
                itemResponses
        );
    }
}

