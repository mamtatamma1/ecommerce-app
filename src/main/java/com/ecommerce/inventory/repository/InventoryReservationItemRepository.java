package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.model.InventoryReservationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryReservationItemRepository extends JpaRepository<InventoryReservationItem, Long> {

    List<InventoryReservationItem> findByReservation_Id(Long reservationId);

    Optional<InventoryReservationItem> findByReservation_IdAndProduct_Id(
            Long reservationId,
            Long productId
    );
}
