package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.dto.ProductSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for Product operations
 */
public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    ProductResponse getProductById(Long id);

    ProductResponse getProductBySku(String sku);

    Page<ProductResponse> getAllProducts(Pageable pageable);

    Page<ProductResponse> searchProducts(ProductSearchCriteria criteria, Pageable pageable);

    List<ProductResponse> getProductsByCategory(Long categoryId);

    List<ProductResponse> getFeaturedProducts();

    List<ProductResponse> getProductsByBrand(String brand);

    List<String> getAllBrands();

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);

    void activateProduct(Long id);

    void deactivateProduct(Long id);

    void setFeatured(Long id, boolean featured);
}