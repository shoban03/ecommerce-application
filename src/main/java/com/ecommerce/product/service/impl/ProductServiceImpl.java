package com.ecommerce.product.service.impl;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.dto.ProductSearchCriteria;
import com.ecommerce.product.mapper.ProductImageMapper;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.model.Category;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.model.ProductImage;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.repository.specification.ProductSpecification;
import com.ecommerce.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ProductService
 * Follows Single Responsibility Principle
 * Uses Specification Pattern for dynamic queries
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final ProductImageMapper productImageMapper;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creating new product with name: {}", request.getName());

        // Validate SKU uniqueness if provided
        if (request.getSku() != null && productRepository.existsBySku(request.getSku())) {
            throw new BusinessException("Product with SKU already exists: " + request.getSku());
        }

        // Validate category exists
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        if (!category.getActive()) {
            throw new BusinessException("Cannot add product to inactive category");
        }

        Product product = productMapper.toEntity(request);
        product.setCategory(category);

        // Handle images if provided
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            List<ProductImage> images = productImageMapper.toEntityList(request.getImages());
            images.forEach(product::addImage);

            // Ensure only one primary image
            ensureSinglePrimaryImage(images);
        }

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());

        return productMapper.toResponse(savedProduct, productImageMapper);
    }

    @Override
    @Cacheable(value = "products", key = "#id")
    public ProductResponse getProductById(Long id) {
        log.debug("Fetching product with ID: {}", id);

        Product product = productRepository.findByIdWithImages(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        return productMapper.toResponse(product, productImageMapper);
    }

    @Override
    public ProductResponse getProductBySku(String sku) {
        log.debug("Fetching product with SKU: {}", sku);

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "sku", sku));

        return productMapper.toResponse(product, productImageMapper);
    }

    @Override
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        log.debug("Fetching all products with pagination: {}", pageable);

        Page<Product> products = productRepository.findAll(pageable);
        return products.map(productMapper::toResponse);
    }

    @Override
    public Page<ProductResponse> searchProducts(ProductSearchCriteria criteria, Pageable pageable) {
        log.debug("Searching products with criteria: {}", criteria);

        // Use Specification Pattern for dynamic query building
        Page<Product> products = productRepository.findAll(
                ProductSpecification.withCriteria(criteria),
                pageable
        );

        return products.map(productMapper::toResponse);
    }

    @Override
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        log.debug("Fetching products for category ID: {}", categoryId);

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category", "id", categoryId);
        }

        List<Product> products = productRepository.findByCategoryId(categoryId);
        return productMapper.toResponseList(products);
    }

    @Override
    @Cacheable(value = "products", key = "'featured'")
    public List<ProductResponse> getFeaturedProducts() {
        log.debug("Fetching featured products");

        List<Product> products = productRepository.findByFeaturedTrueAndActiveTrue();
        return productMapper.toResponseList(products);
    }

    @Override
    public List<ProductResponse> getProductsByBrand(String brand) {
        log.debug("Fetching products for brand: {}", brand);

        List<Product> products = productRepository.findByBrandAndActiveTrue(brand);
        return productMapper.toResponseList(products);
    }

    @Override
    @Cacheable(value = "products", key = "'brands'")
    public List<String> getAllBrands() {
        log.debug("Fetching all distinct brands");
        return productRepository.findAllDistinctBrands();
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        log.info("Updating product with ID: {}", id);

        Product product = productRepository.findByIdWithImages(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        // Validate SKU uniqueness if changed
        if (request.getSku() != null &&
                !request.getSku().equals(product.getSku()) &&
                productRepository.existsBySku(request.getSku())) {
            throw new BusinessException("Product with SKU already exists: " + request.getSku());
        }

        // Update category if changed
        if (!product.getCategory().getId().equals(request.getCategoryId())) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

            if (!category.getActive()) {
                throw new BusinessException("Cannot move product to inactive category");
            }

            product.setCategory(category);
        }

        productMapper.updateEntityFromRequest(request, product);

        // Update images if provided
        if (request.getImages() != null) {
            // Clear existing images
            product.getImages().clear();

            // Add new images
            List<ProductImage> newImages = productImageMapper.toEntityList(request.getImages());
            newImages.forEach(product::addImage);

            // Ensure only one primary image
            ensureSinglePrimaryImage(newImages);
        }

        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully with ID: {}", updatedProduct.getId());

        return productMapper.toResponse(updatedProduct, productImageMapper);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);

        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", "id", id);
        }

        // TODO: Check if product is in any active orders or carts
        // For now, we'll allow deletion

        productRepository.deleteById(id);
        log.info("Product deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public void activateProduct(Long id) {
        log.info("Activating product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        product.setActive(true);
        productRepository.save(product);

        log.info("Product activated successfully with ID: {}", id);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public void deactivateProduct(Long id) {
        log.info("Deactivating product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        product.setActive(false);
        productRepository.save(product);

        log.info("Product deactivated successfully with ID: {}", id);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void setFeatured(Long id, boolean featured) {
        log.info("Setting product {} as featured: {}", id, featured);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        product.setFeatured(featured);
        productRepository.save(product);

        log.info("Product featured status updated successfully for ID: {}", id);
    }

    /**
     * Helper method to ensure only one image is set as primary
     * Follows Single Responsibility Principle
     */
    private void ensureSinglePrimaryImage(List<ProductImage> images) {
        long primaryCount = images.stream().filter(ProductImage::getIsPrimary).count();

        if (primaryCount == 0 && !images.isEmpty()) {
            // Set first image as primary if none specified
            images.get(0).setIsPrimary(true);
        } else if (primaryCount > 1) {
            // Keep only first primary, set others to false
            boolean foundFirst = false;
            for (ProductImage image : images) {
                if (image.getIsPrimary()) {
                    if (foundFirst) {
                        image.setIsPrimary(false);
                    } else {
                        foundFirst = true;
                    }
                }
            }
        }
    }
}