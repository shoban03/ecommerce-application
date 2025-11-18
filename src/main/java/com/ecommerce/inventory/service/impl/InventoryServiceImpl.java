package com.ecommerce.inventory.service.impl;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.inventory.dto.InventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.StockAdjustmentRequest;
import com.ecommerce.inventory.mapper.InventoryMapper;
import com.ecommerce.inventory.model.Inventory;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of InventoryService
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final InventoryMapper inventoryMapper;

    @Override
    @Transactional
    public InventoryResponse createInventory(InventoryRequest request) {

        if (inventoryRepository.existsByProductId(request.getProductId())) {
            throw new BusinessException("Inventory already exists for product: " + request.getProductId());
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));

        Inventory inventory = inventoryMapper.toEntity(request);
        inventory.setProduct(product);

        Inventory savedInventory = inventoryRepository.save(inventory);
        log.info("Inventory created successfully for product ID: {}", request.getProductId());

        return inventoryMapper.toResponse(savedInventory);
    }

    @Override
    @Cacheable(value = "inventory", key = "#id")
    public InventoryResponse getInventoryById(Long id) {

        Inventory inventory = inventoryRepository.findByIdWithProduct(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "id", id));

        return inventoryMapper.toResponse(inventory);
    }

    @Override
    @Cacheable(value = "inventory", key = "'product-' + #productId")
    public InventoryResponse getInventoryByProductId(Long productId) {

        Inventory inventory = inventoryRepository.findByProductIdWithProduct(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", productId));

        return inventoryMapper.toResponse(inventory);
    }

    @Override
    public List<InventoryResponse> getAllInventory() {

        List<Inventory> inventories = inventoryRepository.findAll();
        return inventoryMapper.toResponseList(inventories);
    }

    @Override
    public List<InventoryResponse> getLowStockItems() {

        List<Inventory> lowStockItems = inventoryRepository.findLowStockItems();
        return inventoryMapper.toResponseList(lowStockItems);
    }

    @Override
    public List<InventoryResponse> getOutOfStockItems() {

        List<Inventory> outOfStockItems = inventoryRepository.findOutOfStockItems();
        return inventoryMapper.toResponseList(outOfStockItems);
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public InventoryResponse updateInventory(Long id, InventoryRequest request) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "id", id));

        inventory.setQuantity(request.getQuantity());
        inventory.setReservedQuantity(request.getReservedQuantity());
        inventory.setLowStockThreshold(request.getLowStockThreshold());

        Inventory updatedInventory = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(updatedInventory);
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public void deleteInventory(Long id) {

        if (!inventoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Inventory", "id", id);
        }

        inventoryRepository.deleteById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public InventoryResponse addStock(Long productId, StockAdjustmentRequest request) {

        Inventory inventory = inventoryRepository.findByProductIdWithProduct(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", productId));

        inventory.addStock(request.getQuantity());
        Inventory updatedInventory = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(updatedInventory);
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public InventoryResponse removeStock(Long productId, StockAdjustmentRequest request) {

        Inventory inventory = inventoryRepository.findByProductIdWithProduct(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", productId));

        inventory.removeStock(request.getQuantity());
        Inventory updatedInventory = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(updatedInventory);
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public InventoryResponse reserveStock(Long productId, Integer quantity) {
        log.info("Reserving stock for product ID: {}, quantity: {}", productId, quantity);

        Inventory inventory = inventoryRepository.findByProductIdWithProduct(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", productId));

        inventory.reserveStock(quantity);
        Inventory updatedInventory = inventoryRepository.save(inventory);

        log.info("Stock reserved successfully for product ID: {}", productId);
        return inventoryMapper.toResponse(updatedInventory);
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public InventoryResponse releaseReservedStock(Long productId, Integer quantity) {
        log.info("Releasing reserved stock for product ID: {}, quantity: {}", productId, quantity);

        Inventory inventory = inventoryRepository.findByProductIdWithProduct(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", productId));

        inventory.releaseReservedStock(quantity);
        Inventory updatedInventory = inventoryRepository.save(inventory);

        log.info("Reserved stock released successfully for product ID: {}", productId);
        return inventoryMapper.toResponse(updatedInventory);
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public InventoryResponse confirmStockRemoval(Long productId, Integer quantity) {
        log.info("Confirming stock removal for product ID: {}, quantity: {}", productId, quantity);

        Inventory inventory = inventoryRepository.findByProductIdWithProduct(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", productId));

        inventory.confirmStockRemoval(quantity);
        Inventory updatedInventory = inventoryRepository.save(inventory);

        log.info("Stock removal confirmed successfully for product ID: {}", productId);
        return inventoryMapper.toResponse(updatedInventory);
    }

    @Override
    public boolean checkStockAvailability(Long productId, Integer quantity) {
        log.debug("Checking stock availability for product ID: {}, quantity: {}", productId, quantity);

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", productId));

        return inventory.hasSufficientStock(quantity);
    }
}