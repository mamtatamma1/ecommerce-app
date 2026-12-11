
package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.CreateInventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.UpdateInventoryRequest;
import com.ecommerce.inventory.model.Inventory;
import com.ecommerce.inventory.model.InventoryReservation;
import com.ecommerce.inventory.model.InventoryReservationItem;
import com.ecommerce.inventory.model.ReservationStatus;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.InventoryReservationItemRepository;
import com.ecommerce.inventory.repository.InventoryReservationRepository;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderItem;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryReservationRepository reservationRepository;

    @Mock
    private InventoryReservationItemRepository reservationItemRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Product createProduct() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setPrice(50000.0);
        return product;
    }

    private Inventory createInventory(Product product, int available, int reserved) {
        Inventory inventory = new Inventory();
        inventory.setId(1L);
        inventory.setProduct(product);
        inventory.setAvailableQuantity(available);
        inventory.setReservedQuantity(reserved);
        return inventory;
    }

    private Order createOrder(Product product, int quantity) {
        OrderItem orderItem = new OrderItem();
        orderItem.setProduct(product);
        orderItem.setQuantity(quantity);

        Order order = new Order();
        order.setId(1L);
        order.setOrderItems(List.of(orderItem));

        return order;
    }

    private InventoryReservation createReservation(Order order) {
        InventoryReservation reservation = new InventoryReservation();
        reservation.setId(1L);
        reservation.setOrder(order);
        reservation.setStatus(ReservationStatus.RESERVED);
        return reservation;
    }

    private InventoryReservationItem createReservationItem(
            InventoryReservation reservation,
            Product product,
            int quantity) {

        InventoryReservationItem item = new InventoryReservationItem();
        item.setId(1L);
        item.setReservation(reservation);
        item.setProduct(product);
        item.setQuantity(quantity);

        return item;
    }

    // ---------------------------------------------------------
    // CREATE INVENTORY TESTS
    // ---------------------------------------------------------

    @Test
    void createInventory_shouldCreateInventorySuccessfully() {

        Product product = createProduct();
        CreateInventoryRequest request = new CreateInventoryRequest(100);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(inventoryRepository.existsByProduct_Id(1L))
                .thenReturn(false);

        when(inventoryRepository.save(any(Inventory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryResponse response =
                inventoryService.createInventory(1L, request);

        assertEquals(1L, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(100, response.getAvailableQuantity());
        assertEquals(0, response.getReservedQuantity());
        assertEquals(100, response.getTotalQuantity());

        verify(inventoryRepository).save(any(Inventory.class));
    }

    @Test
    void createInventory_shouldRejectDuplicateInventory() {

        Product product = createProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(inventoryRepository.existsByProduct_Id(1L))
                .thenReturn(true);

        CreateInventoryRequest request = new CreateInventoryRequest(100);

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.createInventory(1L, request)
        );

        verify(inventoryRepository, never()).save(any(Inventory.class));
    }

    // ---------------------------------------------------------
    // ADD STOCK TESTS
    // ---------------------------------------------------------

    @Test
    void addStock_shouldIncreaseAvailableQuantity() {

        Product product = createProduct();
        Inventory inventory = createInventory(product, 10, 2);

        UpdateInventoryRequest request = new UpdateInventoryRequest(5);

        when(inventoryRepository.findWithLockByProduct_Id(1L))
                .thenReturn(Optional.of(inventory));

        InventoryResponse response =
                inventoryService.addStock(1L, request);

        assertEquals(15, response.getAvailableQuantity());
        assertEquals(2, response.getReservedQuantity());
        assertEquals(17, response.getTotalQuantity());

        verify(inventoryRepository).findWithLockByProduct_Id(1L);
    }

    // ---------------------------------------------------------
    // RESERVE STOCK TESTS
    // ---------------------------------------------------------

    @Test
    void reserveStock_shouldReserveStockSuccessfully() {

        Product product = createProduct();
        Order order = createOrder(product, 3);
        Inventory inventory = createInventory(product, 10, 0);

        when(reservationRepository.existsByOrder_Id(1L))
                .thenReturn(false);

        when(reservationRepository.save(any(InventoryReservation.class)))
                .thenAnswer(invocation -> {
                    InventoryReservation reservation = invocation.getArgument(0);
                    reservation.setId(1L);
                    return reservation;
                });

        when(inventoryRepository.findWithLockByProduct_Id(1L))
                .thenReturn(Optional.of(inventory));

        inventoryService.reserveStock(order);

        assertEquals(7, inventory.getAvailableQuantity());
        assertEquals(3, inventory.getReservedQuantity());

        verify(reservationRepository).save(any(InventoryReservation.class));
        verify(reservationItemRepository).save(any(InventoryReservationItem.class));
    }

    @Test
    void reserveStock_shouldRejectInsufficientStock() {

        Product product = createProduct();
        Order order = createOrder(product, 15);
        Inventory inventory = createInventory(product, 10, 0);

        when(reservationRepository.existsByOrder_Id(1L))
                .thenReturn(false);

        when(reservationRepository.save(any(InventoryReservation.class)))
                .thenAnswer(invocation -> {
                    InventoryReservation reservation = invocation.getArgument(0);
                    reservation.setId(1L);
                    return reservation;
                });

        when(inventoryRepository.findWithLockByProduct_Id(1L))
                .thenReturn(Optional.of(inventory));

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.reserveStock(order)
        );

        assertEquals(10, inventory.getAvailableQuantity());
        assertEquals(0, inventory.getReservedQuantity());

        verify(reservationItemRepository, never())
                .save(any(InventoryReservationItem.class));
    }

    @Test
    void reserveStock_shouldRejectDuplicateReservation() {

        Product product = createProduct();
        Order order = createOrder(product, 2);

        when(reservationRepository.existsByOrder_Id(1L))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.reserveStock(order)
        );

        verify(reservationRepository, never())
                .save(any(InventoryReservation.class));

        verify(inventoryRepository, never())
                .findWithLockByProduct_Id(anyLong());
    }

    // ---------------------------------------------------------
    // CONFIRM RESERVATION TESTS
    // ---------------------------------------------------------

    @Test
    void confirmReservation_shouldReduceReservedQuantity() {

        Product product = createProduct();
        Order order = createOrder(product, 3);

        InventoryReservation reservation = createReservation(order);
        InventoryReservationItem item =
                createReservationItem(reservation, product, 3);

        Inventory inventory = createInventory(product, 7, 3);

        when(reservationRepository.findByOrder_Id(1L))
                .thenReturn(Optional.of(reservation));

        when(reservationItemRepository.findByReservation_Id(1L))
                .thenReturn(List.of(item));

        when(inventoryRepository.findWithLockByProduct_Id(1L))
                .thenReturn(Optional.of(inventory));

        inventoryService.confirmReservation(1L);

        assertEquals(7, inventory.getAvailableQuantity());
        assertEquals(0, inventory.getReservedQuantity());
        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
    }

    @Test
    void confirmReservation_shouldRejectAlreadyConfirmedReservation() {

        Product product = createProduct();
        Order order = createOrder(product, 3);

        InventoryReservation reservation = createReservation(order);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findByOrder_Id(1L))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.confirmReservation(1L)
        );

        verify(reservationItemRepository, never())
                .findByReservation_Id(anyLong());
    }

    // ---------------------------------------------------------
    // RELEASE RESERVATION TESTS
    // ---------------------------------------------------------

    @Test
    void releaseReservation_shouldReturnStockToAvailableQuantity() {

        Product product = createProduct();
        Order order = createOrder(product, 3);

        InventoryReservation reservation = createReservation(order);
        InventoryReservationItem item =
                createReservationItem(reservation, product, 3);

        Inventory inventory = createInventory(product, 7, 3);

        when(reservationRepository.findByOrder_Id(1L))
                .thenReturn(Optional.of(reservation));

        when(reservationItemRepository.findByReservation_Id(1L))
                .thenReturn(List.of(item));

        when(inventoryRepository.findWithLockByProduct_Id(1L))
                .thenReturn(Optional.of(inventory));

        inventoryService.releaseReservation(1L);

        assertEquals(10, inventory.getAvailableQuantity());
        assertEquals(0, inventory.getReservedQuantity());
        assertEquals(ReservationStatus.RELEASED, reservation.getStatus());
    }

    @Test
    void releaseReservation_shouldRejectAlreadyReleasedReservation() {

        Product product = createProduct();
        Order order = createOrder(product, 3);

        InventoryReservation reservation = createReservation(order);
        reservation.setStatus(ReservationStatus.RELEASED);

        when(reservationRepository.findByOrder_Id(1L))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.releaseReservation(1L)
        );

        verify(reservationItemRepository, never())
                .findByReservation_Id(anyLong());
    }
}
