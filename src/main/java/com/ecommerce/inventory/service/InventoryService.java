package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.StockAdjustmentRequest;

import java.util.List;

/**
 * Service interface for Inventory operations
 */
public interface InventoryService {

    InventoryResponse createInventory(InventoryRequest request);

    InventoryResponse getInventoryById(Long id);

    InventoryResponse getInventoryByProductId(Long productId);

    List<InventoryResponse> getAllInventory();

    List<InventoryResponse> getLowStockItems();

    List<InventoryResponse> getOutOfStockItems();

    InventoryResponse updateInventory(Long id, InventoryRequest request);

    void deleteInventory(Long id);

    InventoryResponse addStock(Long productId, StockAdjustmentRequest request);

    InventoryResponse removeStock(Long productId, StockAdjustmentRequest request);

    InventoryResponse reserveStock(Long productId, Integer quantity);

    InventoryResponse releaseReservedStock(Long productId, Integer quantity);

    InventoryResponse confirmStockRemoval(Long productId, Integer quantity);

    boolean checkStockAvailability(Long productId, Integer quantity);
}