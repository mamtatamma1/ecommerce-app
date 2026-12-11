
package com.ecommerce.inventory.service;

import com.ecommerce.exception.ResourceNotFoundException;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final InventoryReservationRepository reservationRepository;
    private final InventoryReservationItemRepository reservationItemRepository;

    // 1. Create inventory for a product
    @Transactional
    public InventoryResponse createInventory(
            Long productId,
            CreateInventoryRequest request) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: " + productId));

        if (inventoryRepository.existsByProduct_Id(productId)) {
            throw new IllegalStateException(
                    "Inventory already exists for product id: " + productId);
        }

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setAvailableQuantity(request.getAvailableQuantity());
        inventory.setReservedQuantity(0);

        Inventory savedInventory = inventoryRepository.save(inventory);

        return mapToResponse(savedInventory);
    }

    // 2. Get inventory by product ID
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductId(Long productId) {

        Inventory inventory = inventoryRepository
                .findByProduct_Id(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Inventory not found for product id: " + productId));

        return mapToResponse(inventory);
    }

    // 3. Get all inventory records
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // 4. Add stock to existing inventory
    @Transactional
    public InventoryResponse addStock(
            Long productId,
            UpdateInventoryRequest request) {

        Inventory inventory = inventoryRepository
                .findWithLockByProduct_Id(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Inventory not found for product id: " + productId));

        inventory.setAvailableQuantity(
                Math.addExact(
                        inventory.getAvailableQuantity(),
                        request.getQuantity()
                )
        );

        return mapToResponse(inventory);
    }


    @Transactional
    public void reserveStock(Order order) {

        // Prevent duplicate reservation creation
        if (reservationRepository.existsByOrder_Id(order.getId())) {
            throw new IllegalStateException(
                    "Inventory reservation already exists for order id: "
                            + order.getId()
            );
        }

        // Create reservation record
        InventoryReservation reservation = new InventoryReservation();
        reservation.setOrder(order);
        reservation.setStatus(ReservationStatus.RESERVED);

        InventoryReservation savedReservation =
                reservationRepository.save(reservation);

        // Process products in a consistent order to reduce deadlocks
        order.getOrderItems().stream()
                .sorted(Comparator.comparing(
                        (OrderItem item) -> item.getProduct().getId()
                ))
                .forEach(orderItem -> {

                    Long productId = orderItem.getProduct().getId();
                    Integer quantity = orderItem.getQuantity();

                    Inventory inventory = inventoryRepository
                            .findWithLockByProduct_Id(productId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Inventory not found for product id: "
                                                    + productId
                                    )
                            );

                    if (inventory.getAvailableQuantity() < quantity) {
                        throw new IllegalStateException(
                                "Insufficient stock for product id: "
                                        + productId
                        );
                    }

                    // Move stock from available to reserved
                    inventory.setAvailableQuantity(
                            inventory.getAvailableQuantity() - quantity
                    );

                    inventory.setReservedQuantity(
                            Math.addExact(
                                    inventory.getReservedQuantity(),
                                    quantity
                            )
                    );

                    // Record the reserved product and quantity
                    InventoryReservationItem reservationItem =
                            new InventoryReservationItem();

                    reservationItem.setReservation(savedReservation);
                    reservationItem.setProduct(orderItem.getProduct());
                    reservationItem.setQuantity(quantity);

                    reservationItemRepository.save(reservationItem);
                });
    }

    @Transactional
    public void confirmReservation(Long orderId) {

        InventoryReservation reservation = reservationRepository
                .findByOrder_Id(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Inventory reservation not found for order id: " + orderId
                        )
                );

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Only RESERVED inventory can be confirmed for order id: " + orderId
            );
        }

        List<InventoryReservationItem> items =
                reservationItemRepository.findByReservation_Id(reservation.getId());

        items.stream()
                .sorted(Comparator.comparing(
                        (InventoryReservationItem item) -> item.getProduct().getId()
                ))
                .forEach(item -> {

                    Long productId = item.getProduct().getId();

                    Inventory inventory = inventoryRepository
                            .findWithLockByProduct_Id(productId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Inventory not found for product id: " + productId
                                    )
                            );

                    inventory.setReservedQuantity(
                            inventory.getReservedQuantity() - item.getQuantity()
                    );
                });

        reservation.setStatus(ReservationStatus.CONFIRMED);
    }

    @Transactional
    public void releaseReservation(Long orderId) {

        InventoryReservation reservation = reservationRepository
                .findByOrder_Id(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Inventory reservation not found for order id: " + orderId
                        )
                );

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Only RESERVED inventory can be released for order id: " + orderId
            );
        }

        List<InventoryReservationItem> items =
                reservationItemRepository.findByReservation_Id(reservation.getId());

        items.stream()
                .sorted(Comparator.comparing(
                        (InventoryReservationItem item) -> item.getProduct().getId()
                ))
                .forEach(item -> {

                    Long productId = item.getProduct().getId();
                    Integer quantity = item.getQuantity();

                    Inventory inventory = inventoryRepository
                            .findWithLockByProduct_Id(productId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Inventory not found for product id: " + productId
                                    )
                            );

                    inventory.setAvailableQuantity(
                            Math.addExact(inventory.getAvailableQuantity(), quantity)
                    );

                    inventory.setReservedQuantity(
                            inventory.getReservedQuantity() - quantity
                    );
                });

        reservation.setStatus(ReservationStatus.RELEASED);
    }

    // Convert entity into response DTO
    private InventoryResponse mapToResponse(Inventory inventory) {

        Integer available = inventory.getAvailableQuantity();
        Integer reserved = inventory.getReservedQuantity();

        return new InventoryResponse(
                inventory.getId(),
                inventory.getProduct().getId(),
                inventory.getProduct().getName(),
                available,
                reserved,
                Math.addExact(available, reserved)
        );
    }

}
