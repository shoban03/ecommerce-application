package com.ecommerce.product.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.product.dto.ProductImageRequest;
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
import com.ecommerce.product.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductServiceImpl
 * Tests business logic in isolation using mocks
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Product Service Tests")
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ProductImageMapper productImageMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product testProduct;
    private ProductRequest productRequest;
    private ProductResponse productResponse;
    private Category testCategory;
    private ProductImage testImage;
    private ProductImageRequest imageRequest;

    @BeforeEach
    void setUp() {
        // Setup test category
        testCategory = Category.builder()
                .id(1L)
                .name("Electronics")
                .description("Electronic devices")
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Setup test image
        testImage = ProductImage.builder()
                .id(1L)
                .imageUrl("https://example.com/image.jpg")
                .altText("Product Image")
                .isPrimary(true)
                .displayOrder(0)
                .build();

        imageRequest = ProductImageRequest.builder()
                .imageUrl("https://example.com/image.jpg")
                .altText("Product Image")
                .isPrimary(true)
                .displayOrder(0)
                .build();

        // Setup test product
        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("99.99"))
                .category(testCategory)
                .brand("TestBrand")
                .sku("TEST-001")
                .images(new ArrayList<>(Arrays.asList(testImage)))
                .active(true)
                .featured(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        productRequest = ProductRequest.builder()
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("99.99"))
                .categoryId(1L)
                .brand("TestBrand")
                .sku("TEST-001")
                .images(Arrays.asList(imageRequest))
                .active(true)
                .featured(false)
                .build();

        productResponse = ProductResponse.builder()
                .id(1L)
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("99.99"))
                .categoryId(1L)
                .categoryName("Electronics")
                .brand("TestBrand")
                .sku("TEST-001")
                .active(true)
                .featured(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProductSuccessfully() {
        // Given
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.of(testCategory));
        when(productMapper.toEntity(any(ProductRequest.class))).thenReturn(testProduct);
        when(productImageMapper.toEntityList(anyList())).thenReturn(Arrays.asList(testImage));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(productMapper.toResponse(any(Product.class), any())).thenReturn(productResponse);

        // When
        ProductResponse result = productService.createProduct(productRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(productRequest.getName());
        assertThat(result.getPrice()).isEqualByComparingTo(productRequest.getPrice());

        verify(productRepository).existsBySku(productRequest.getSku());
        verify(categoryRepository).findById(productRequest.getCategoryId());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when SKU already exists")
    void shouldThrowExceptionWhenSkuExists() {
        // Given
        when(productRepository.existsBySku(anyString())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(productRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("SKU already exists");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when category not found")
    void shouldThrowExceptionWhenCategoryNotFound() {
        // Given
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(productRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category not found");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when category is inactive")
    void shouldThrowExceptionWhenCategoryInactive() {
        // Given
        testCategory.setActive(false);
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.of(testCategory));

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(productRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inactive category");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should get product by ID successfully")
    void shouldGetProductByIdSuccessfully() {
        // Given
        when(productRepository.findByIdWithImages(anyLong())).thenReturn(Optional.of(testProduct));
        when(productMapper.toResponse(any(Product.class), any())).thenReturn(productResponse);

        // When
        ProductResponse result = productService.getProductById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(productRepository).findByIdWithImages(1L);
    }

    @Test
    @DisplayName("Should throw exception when product not found by ID")
    void shouldThrowExceptionWhenProductNotFoundById() {
        // Given
        when(productRepository.findByIdWithImages(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.getProductById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found");

        verify(productRepository).findByIdWithImages(1L);
    }

    @Test
    @DisplayName("Should get product by SKU successfully")
    void shouldGetProductBySkuSuccessfully() {
        // Given
        when(productRepository.findBySku(anyString())).thenReturn(Optional.of(testProduct));
        when(productMapper.toResponse(any(Product.class), any())).thenReturn(productResponse);

        // When
        ProductResponse result = productService.getProductBySku("TEST-001");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSku()).isEqualTo("TEST-001");

        verify(productRepository).findBySku("TEST-001");
    }

    @Test
    @DisplayName("Should get all products with pagination")
    void shouldGetAllProductsWithPagination() {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);

        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);
        when(productMapper.toResponse(any(Product.class))).thenReturn(productResponse);

        // When
        Page<ProductResponse> result = productService.getAllProducts(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);

        verify(productRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Should search products with criteria")
    void shouldSearchProductsWithCriteria() {
        // Given
        ProductSearchCriteria criteria = ProductSearchCriteria.builder()
                .name("Test")
                .minPrice(new BigDecimal("50.00"))
                .maxPrice(new BigDecimal("150.00"))
                .active(true)
                .build();

        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(productPage);
        when(productMapper.toResponse(any(Product.class))).thenReturn(productResponse);

        // When
        Page<ProductResponse> result = productService.searchProducts(criteria, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);

        verify(productRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    @DisplayName("Should get products by category")
    void shouldGetProductsByCategory() {
        // Given
        when(categoryRepository.existsById(anyLong())).thenReturn(true);
        when(productRepository.findByCategoryId(anyLong())).thenReturn(Arrays.asList(testProduct));
        when(productMapper.toResponseList(anyList())).thenReturn(Arrays.asList(productResponse));

        // When
        List<ProductResponse> result = productService.getProductsByCategory(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);

        verify(productRepository).findByCategoryId(1L);
    }

    @Test
    @DisplayName("Should get featured products")
    void shouldGetFeaturedProducts() {
        // Given
        when(productRepository.findByFeaturedTrueAndActiveTrue())
                .thenReturn(Arrays.asList(testProduct));
        when(productMapper.toResponseList(anyList())).thenReturn(Arrays.asList(productResponse));

        // When
        List<ProductResponse> result = productService.getFeaturedProducts();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);

        verify(productRepository).findByFeaturedTrueAndActiveTrue();
    }

    @Test
    @DisplayName("Should update product successfully")
    void shouldUpdateProductSuccessfully() {
        // Given
        when(productRepository.findByIdWithImages(anyLong())).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);
        when(productMapper.toResponse(any(Product.class), any())).thenReturn(productResponse);
        doNothing().when(productMapper).updateEntityFromRequest(any(), any());

        // When
        ProductResponse result = productService.updateProduct(1L, productRequest);

        // Then
        assertThat(result).isNotNull();

        verify(productRepository).findByIdWithImages(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should delete product successfully")
    void shouldDeleteProductSuccessfully() {
        // Given
        when(productRepository.existsById(anyLong())).thenReturn(true);
        doNothing().when(productRepository).deleteById(anyLong());

        // When
        productService.deleteProduct(1L);

        // Then
        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should activate product successfully")
    void shouldActivateProductSuccessfully() {
        // Given
        when(productRepository.findById(anyLong())).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        productService.activateProduct(1L);

        // Then
        verify(productRepository).findById(1L);
        verify(productRepository).save(testProduct);
        assertThat(testProduct.getActive()).isTrue();
    }

    @Test
    @DisplayName("Should deactivate product successfully")
    void shouldDeactivateProductSuccessfully() {
        // Given
        when(productRepository.findById(anyLong())).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        productService.deactivateProduct(1L);

        // Then
        verify(productRepository).findById(1L);
        verify(productRepository).save(testProduct);
        assertThat(testProduct.getActive()).isFalse();
    }

    @Test
    @DisplayName("Should set product as featured")
    void shouldSetProductAsFeatured() {
        // Given
        when(productRepository.findById(anyLong())).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        productService.setFeatured(1L, true);

        // Then
        verify(productRepository).findById(1L);
        verify(productRepository).save(testProduct);
        assertThat(testProduct.getFeatured()).isTrue();
    }

    @Test
    @DisplayName("Should get all brands")
    void shouldGetAllBrands() {
        // Given
        List<String> brands = Arrays.asList("Brand1", "Brand2", "Brand3");
        when(productRepository.findAllDistinctBrands()).thenReturn(brands);

        // When
        List<String> result = productService.getAllBrands();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly("Brand1", "Brand2", "Brand3");

        verify(productRepository).findAllDistinctBrands();
    }
}