package com.ecommerce.inventory.model;

import com.ecommerce.product.model.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Inventory entity for managing product stock
 */
@Entity
@Table(name = "inventory", indexes = {
        @Index(name = "idx_inventory_product", columnList = "product_id", unique = true)
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer reservedQuantity = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer lowStockThreshold = 10;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Business logic methods

    /**
     * Get available quantity (not reserved)
     */
    public Integer getAvailableQuantity() {
        return quantity - reservedQuantity;
    }


    public boolean isLowStock() {
        return getAvailableQuantity() <= lowStockThreshold;
    }


    public boolean isInStock() {
        return getAvailableQuantity() > 0;
    }

    public boolean hasSufficientStock(Integer requiredQuantity) {
        return getAvailableQuantity() >= requiredQuantity;
    }


    public void reserveStock(Integer amount) {
        if (!hasSufficientStock(amount)) {
            throw new IllegalStateException("Insufficient stock available");
        }
        this.reservedQuantity += amount;
    }


    public void releaseReservedStock(Integer amount) {
        if (amount > this.reservedQuantity) {
            throw new IllegalStateException("Cannot release more than reserved");
        }
        this.reservedQuantity -= amount;
    }


    public void confirmStockRemoval(Integer amount) {
        if (amount > this.reservedQuantity) {
            throw new IllegalStateException("Cannot confirm more than reserved");
        }
        this.quantity -= amount;
        this.reservedQuantity -= amount;
    }

    public void addStock(Integer amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.quantity += amount;
    }


    public void removeStock(Integer amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amount > getAvailableQuantity()) {
            throw new IllegalStateException("Cannot remove more than available");
        }
        this.quantity -= amount;
    }
}