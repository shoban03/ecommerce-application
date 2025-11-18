package com.ecommerce.inventory.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.inventory.dto.InventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.StockAdjustmentRequest;
import com.ecommerce.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Inventory management
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory Management", description = "APIs for managing product inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    @Operation(summary = "Create inventory", description = "Create inventory record for a product")
    public ResponseEntity<ApiResponse<InventoryResponse>> createInventory(
            @Valid @RequestBody InventoryRequest request) {

        InventoryResponse response = inventoryService.createInventory(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Inventory created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get inventory by ID", description = "Retrieve inventory details by ID")
    public ResponseEntity<ApiResponse<InventoryResponse>> getInventoryById(
            @Parameter(description = "Inventory ID") @PathVariable Long id) {

        InventoryResponse response = inventoryService.getInventoryById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get inventory by product ID", description = "Retrieve inventory for a specific product")
    public ResponseEntity<ApiResponse<InventoryResponse>> getInventoryByProductId(
            @Parameter(description = "Product ID") @PathVariable Long productId) {

        InventoryResponse response = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Get all inventory", description = "Retrieve all inventory records")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getAllInventory() {

        List<InventoryResponse> inventories = inventoryService.getAllInventory();
        return ResponseEntity.ok(ApiResponse.success(inventories));
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock items", description = "Retrieve items with low stock")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getLowStockItems() {

        List<InventoryResponse> items = inventoryService.getLowStockItems();
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    @GetMapping("/out-of-stock")
    @Operation(summary = "Get out of stock items", description = "Retrieve items that are out of stock")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getOutOfStockItems() {

        List<InventoryResponse> items = inventoryService.getOutOfStockItems();
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update inventory", description = "Update inventory record")
    public ResponseEntity<ApiResponse<InventoryResponse>> updateInventory(
            @Parameter(description = "Inventory ID") @PathVariable Long id,
            @Valid @RequestBody InventoryRequest request) {

        InventoryResponse response = inventoryService.updateInventory(id, request);
        return ResponseEntity.ok(ApiResponse.success("Inventory updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete inventory", description = "Delete inventory record")
    public ResponseEntity<ApiResponse<Void>> deleteInventory(
            @Parameter(description = "Inventory ID") @PathVariable Long id) {

        inventoryService.deleteInventory(id);
        return ResponseEntity.ok(ApiResponse.success("Inventory deleted successfully", null));
    }

    @PostMapping("/product/{productId}/add-stock")
    @Operation(summary = "Add stock", description = "Add stock quantity for a product")
    public ResponseEntity<ApiResponse<InventoryResponse>> addStock(
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Valid @RequestBody StockAdjustmentRequest request) {
        log.info("REST request to add stock for product ID: {}", productId);

        InventoryResponse response = inventoryService.addStock(productId, request);
        return ResponseEntity.ok(ApiResponse.success("Stock added successfully", response));
    }

    @PostMapping("/product/{productId}/remove-stock")
    @Operation(summary = "Remove stock", description = "Remove stock quantity for a product")
    public ResponseEntity<ApiResponse<InventoryResponse>> removeStock(
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Valid @RequestBody StockAdjustmentRequest request) {

        InventoryResponse response = inventoryService.removeStock(productId, request);
        return ResponseEntity.ok(ApiResponse.success("Stock removed successfully", response));
    }

    @PostMapping("/product/{productId}/reserve")
    @Operation(summary = "Reserve stock", description = "Reserve stock for an order")
    public ResponseEntity<ApiResponse<InventoryResponse>> reserveStock(
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Parameter(description = "Quantity to reserve") @RequestParam Integer quantity) {
        log.info("REST request to reserve stock for product ID: {}, quantity: {}", productId, quantity);

        InventoryResponse response = inventoryService.reserveStock(productId, quantity);
        return ResponseEntity.ok(ApiResponse.success("Stock reserved successfully", response));
    }

    @PostMapping("/product/{productId}/release")
    @Operation(summary = "Release reserved stock", description = "Release previously reserved stock")
    public ResponseEntity<ApiResponse<InventoryResponse>> releaseReservedStock(
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Parameter(description = "Quantity to release") @RequestParam Integer quantity) {

        InventoryResponse response = inventoryService.releaseReservedStock(productId, quantity);
        return ResponseEntity.ok(ApiResponse.success("Reserved stock released successfully", response));
    }

    @PostMapping("/product/{productId}/confirm-removal")
    @Operation(summary = "Confirm stock removal", description = "Confirm stock removal after order completion")
    public ResponseEntity<ApiResponse<InventoryResponse>> confirmStockRemoval(
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Parameter(description = "Quantity to confirm") @RequestParam Integer quantity) {

        InventoryResponse response = inventoryService.confirmStockRemoval(productId, quantity);
        return ResponseEntity.ok(ApiResponse.success("Stock removal confirmed successfully", response));
    }

    @GetMapping("/product/{productId}/check-availability")
    @Operation(summary = "Check stock availability", description = "Check if sufficient stock is available")
    public ResponseEntity<ApiResponse<Boolean>> checkStockAvailability(
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Parameter(description = "Required quantity") @RequestParam Integer quantity) {

        boolean available = inventoryService.checkStockAvailability(productId, quantity);
        return ResponseEntity.ok(ApiResponse.success(available));
    }
}