package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Inventory entity
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductId(Long productId);

    boolean existsByProductId(Long productId);

    @Query("SELECT i FROM Inventory i WHERE i.quantity - i.reservedQuantity <= i.lowStockThreshold")
    List<Inventory> findLowStockItems();

    @Query("SELECT i FROM Inventory i WHERE i.quantity - i.reservedQuantity <= 0")
    List<Inventory> findOutOfStockItems();

    @Query("SELECT i FROM Inventory i LEFT JOIN FETCH i.product WHERE i.id = :id")
    Optional<Inventory> findByIdWithProduct(@Param("id") Long id);

    @Query("SELECT i FROM Inventory i LEFT JOIN FETCH i.product WHERE i.product.id = :productId")
    Optional<Inventory> findByProductIdWithProduct(@Param("productId") Long productId);
}