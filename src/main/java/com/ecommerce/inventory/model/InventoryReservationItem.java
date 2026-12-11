package com.ecommerce.inventory.model;

import com.ecommerce.common.BaseAuditableEntity;
import com.ecommerce.product.model.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "inventory_reservation_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_reservation_item_product",
                        columnNames = {"reservation_id", "product_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class InventoryReservationItem extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private InventoryReservation reservation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;
}
