
package com.ecommerce.order.service;

import com.ecommerce.customer.model.Customer;
import com.ecommerce.customer.repository.CustomerRepository;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private OrderService orderService;

    private Customer createTestCustomer() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Test Customer");
        customer.setEmail("test@example.com");
        customer.setPhone("9876543210");
        return customer;
    }

    @Test
    void shouldPlaceOrderSuccessfully() {

        Customer customer = createTestCustomer();

        Product product = new Product(1L, "Keyboard", 1000.0);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setId(1L);
                    return order;
                });

        OrderRequest request = new OrderRequest(
                1L,
                List.of(new OrderRequest.OrderItemRequest(1L, 2))
        );

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(2000.0), response.getTotalAmount());
        assertEquals(OrderStatus.PENDING, response.getStatus());
        assertEquals(1, response.getItems().size());
        assertEquals(1L, response.getCustomerId());
        assertEquals("Test Customer", response.getCustomerName());

        verify(customerRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(inventoryService, times(1)).reserveStock(any(Order.class));
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        OrderRequest request = new OrderRequest(
                1L,
                List.of(new OrderRequest.OrderItemRequest(999L, 1))
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.placeOrder(request)
        );

        verify(orderRepository, never()).save(any(Order.class));
        verify(inventoryService, never()).reserveStock(any(Order.class));
    }

    @Test
    void shouldReturnOrderSuccessfully() {

        Order order = new Order();
        order.setId(1L);
        order.setOrderNumber("ORD-TEST-001");
        order.setTotalAmount(BigDecimal.valueOf(2000));
        order.setStatus(OrderStatus.PENDING);
        order.setCustomer(createTestCustomer());

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        OrderResponse response = orderService.getOrderById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("ORD-TEST-001", response.getOrderNumber());
        assertEquals(OrderStatus.PENDING, response.getStatus());
        assertEquals(1L, response.getCustomerId());
    }

    @Test
    void shouldUpdateOrderStatusSuccessfully() {

        Order order = new Order();
        order.setId(1L);
        order.setOrderNumber("ORD-TEST-002");
        order.setTotalAmount(BigDecimal.valueOf(1000));
        order.setStatus(OrderStatus.PENDING);
        order.setCustomer(createTestCustomer());

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.updateOrderStatus(
                1L,
                OrderStatus.CONFIRMED
        );

        assertEquals(OrderStatus.CONFIRMED, response.getStatus());

        verify(inventoryService, times(1)).confirmReservation(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void shouldRejectInvalidOrderStatusTransition() {

        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.COMPLETED);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalStateException.class,
                () -> orderService.updateOrderStatus(
                        1L,
                        OrderStatus.CANCELLED
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
        verify(inventoryService, never()).confirmReservation(anyLong());
        verify(inventoryService, never()).releaseReservation(anyLong());
    }
}
