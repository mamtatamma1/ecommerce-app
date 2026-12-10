package com.ecommerce.cart.service;

import com.ecommerce.cart.dto.AddCartItemRequest;
import com.ecommerce.cart.dto.CartItemResponse;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.dto.UpdateCartItemRequest;
import com.ecommerce.cart.model.Cart;
import com.ecommerce.cart.model.CartItem;
import com.ecommerce.cart.repository.CartItemRepository;
import com.ecommerce.cart.repository.CartRepository;
import com.ecommerce.customer.model.Customer;
import com.ecommerce.customer.repository.CustomerRepository;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository, CustomerRepository customerRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CartResponse getOrCreateCart(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found with id: " + customerId
                ));

        Cart cart = cartRepository.findByCustomer_Id(customerId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setCustomer(customer);
                    return cartRepository.save(newCart);
                });
        return toCartResponse(cart);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long customerId) {
        Cart cart = getCartEntity(customerId);

        return toCartResponse(cart);
    }

    @Transactional
    public CartResponse addItemToCart(Long customerId, AddCartItemRequest addCartItemRequest) {
        Cart cart = getCartEntity(customerId);

        Product product = productRepository.findById(addCartItemRequest.getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found for product id: " + addCartItemRequest.getProductId()));

        CartItem cartItem = cartItemRepository
                .findByCart_IdAndProduct_Id(cart.getId(), product.getId())
                .orElse(null);

        if(cartItem != null){

            cartItem.setQuantity(
                    cartItem.getQuantity() + addCartItemRequest.getQuantity()
            );

        }else {
             cartItem = new CartItem();
             cartItem.setQuantity(addCartItemRequest.getQuantity());
             cartItem.setProduct(product);

            cart.addItem(cartItem);
        }

        cartRepository.save(cart);

        return toCartResponse(cart);
    }

    @Transactional
    public CartResponse updateCartItem(Long customerId, Long itemId, @Valid UpdateCartItemRequest request) {

        Cart cart = getCartEntity(customerId);
        CartItem cartItem = cartItemRepository
                .findByIdAndCart_Id(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart item not found with id: " + itemId
                ));

        cartItem.setQuantity(request.getQuantity());

        return toCartResponse(cart);
    }

    @Transactional
    public CartResponse removeCartItem(Long customerId, Long itemId) {

        Cart cart = getCartEntity(customerId);
        CartItem cartItem = cartItemRepository
                .findByIdAndCart_Id(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart item not found with id: " + itemId
                ));
        cart.removeItem(cartItem);
        return toCartResponse(cart);
    }

    @Transactional
    public CartResponse clearCart(Long customerId) {
        Cart cart = getCartEntity(customerId);

        cart.getItems().clear();

        return toCartResponse(cart);
    }

    private @NonNull Cart getCartEntity(Long customerId) {
        return cartRepository.findByCustomer_Id(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart not found for customer id: " + customerId
                ));
    }

    // Convert Cart entity into CartResponse DTO
    private CartResponse toCartResponse(Cart cart) {

        List<CartItemResponse> itemResponses = cart.getItems()
                .stream()
                .map(this::toCartItemResponse)
                .toList();

        BigDecimal totalAmount = itemResponses.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                cart.getCustomer().getId(),
                cart.getCustomer().getName(),
                itemResponses,
                totalAmount
        );
    }

    // Convert CartItem entity into CartItemResponse DTO
    private CartItemResponse toCartItemResponse(CartItem cartItem) {

        Product product = cartItem.getProduct();

        BigDecimal unitPrice = BigDecimal.valueOf(product.getPrice());

        BigDecimal subtotal = unitPrice.multiply(
                BigDecimal.valueOf(cartItem.getQuantity())
        );

        return new CartItemResponse(
                cartItem.getId(),
                product.getId(),
                product.getName(),
                unitPrice,
                cartItem.getQuantity(),
                subtotal
        );
    }

}
