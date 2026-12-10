package com.ecommerce.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
public class CartResponse {
    private Long cartId;
    private Long customerId;
    private String customerName;
    private List<CartItemResponse> items;
    private BigDecimal totalAmount;
}
