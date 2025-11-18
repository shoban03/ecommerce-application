package com.ecommerce.product.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.product.dto.CategoryRequest;
import com.ecommerce.product.dto.CategoryResponse;
import com.ecommerce.product.service.CategoryService;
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
 * REST Controller for Category management
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Category Management", description = "APIs for managing product categories")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "Create a new category", description = "Create a new product category")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request) {
        log.info("REST request to create category: {}", request.getName());

        CategoryResponse response = categoryService.createCategory(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieve category details by ID")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(
            @Parameter(description = "Category ID") @PathVariable Long id) {
        log.info("REST request to get category with ID: {}", id);

        CategoryResponse response = categoryService.getCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}/with-children")
    @Operation(summary = "Get category with children", description = "Retrieve category with all sub-categories")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryWithChildren(
            @Parameter(description = "Category ID") @PathVariable Long id) {
        log.info("REST request to get category with children for ID: {}", id);

        CategoryResponse response = categoryService.getCategoryByIdWithChildren(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieve all categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        log.info("REST request to get all categories");

        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/root")
    @Operation(summary = "Get root categories", description = "Retrieve all top-level categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getRootCategories() {
        log.info("REST request to get root categories");

        List<CategoryResponse> categories = categoryService.getRootCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/active")
    @Operation(summary = "Get active categories", description = "Retrieve all active categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getActiveCategories() {
        log.info("REST request to get active categories");

        List<CategoryResponse> categories = categoryService.getActiveCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/{id}/children")
    @Operation(summary = "Get category children", description = "Retrieve all sub-categories of a category")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategoryChildren(
            @Parameter(description = "Parent Category ID") @PathVariable Long id) {
        log.info("REST request to get children for category ID: {}", id);

        List<CategoryResponse> children = categoryService.getCategoryChildren(id);
        return ResponseEntity.ok(ApiResponse.success(children));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update category", description = "Update existing category")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @Parameter(description = "Category ID") @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        log.info("REST request to update category with ID: {}", id);

        CategoryResponse response = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(ApiResponse.success("Category updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category", description = "Delete a category")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @Parameter(description = "Category ID") @PathVariable Long id) {
        log.info("REST request to delete category with ID: {}", id);

        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully", null));
    }

    @GetMapping("/{id}/product-count")
    @Operation(summary = "Get product count", description = "Get number of products in a category")
    public ResponseEntity<ApiResponse<Long>> getProductCount(
            @Parameter(description = "Category ID") @PathVariable Long id) {
        log.info("REST request to get product count for category ID: {}", id);

        Long count = categoryService.getProductCount(id);
        return ResponseEntity.ok(ApiResponse.success(count));
    }
}