package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.model.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    // Normal read
    Optional<Inventory> findByProduct_Id(Long productId);

    // Read with database write lock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inventory> findWithLockByProduct_Id(Long productId);

    boolean existsByProduct_Id(Long productId);
}