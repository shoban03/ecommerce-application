package com.ecommerce.product.repository.specification;

import com.ecommerce.product.dto.ProductSearchCriteria;
import com.ecommerce.product.model.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Specification builder for Product entity
 * Implements Specification Pattern for dynamic query construction
 * Follows Open/Closed Principle - open for extension, closed for modification
 */
public class ProductSpecification {

    private ProductSpecification() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Build specification from search criteria
     * Strategy Pattern - encapsulates query building strategy
     */
    public static Specification<Product> withCriteria(ProductSearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Search term - searches across multiple fields
            if (criteria.getSearchTerm() != null && !criteria.getSearchTerm().isEmpty()) {
                String searchPattern = "%" + criteria.getSearchTerm().toLowerCase() + "%";
                Predicate namePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")), searchPattern);
                Predicate descriptionPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")), searchPattern);
                Predicate brandPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("brand")), searchPattern);

                predicates.add(criteriaBuilder.or(namePredicate, descriptionPredicate, brandPredicate));
            }

            // Name filter
            if (criteria.getName() != null && !criteria.getName().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + criteria.getName().toLowerCase() + "%"));
            }

            // Category filter
            if (criteria.getCategoryId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), criteria.getCategoryId()));
            }

            // Brand filter
            if (criteria.getBrand() != null && !criteria.getBrand().isEmpty()) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("brand")),
                        criteria.getBrand().toLowerCase()));
            }

            // Price range filter
            if (criteria.getMinPrice() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), criteria.getMinPrice()));
            }
            if (criteria.getMaxPrice() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), criteria.getMaxPrice()));
            }

            // Active filter
            if (criteria.getActive() != null) {
                predicates.add(criteriaBuilder.equal(root.get("active"), criteria.getActive()));
            }

            // Featured filter
            if (criteria.getFeatured() != null) {
                predicates.add(criteriaBuilder.equal(root.get("featured"), criteria.getFeatured()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Specification for active products only
     */
    public static Specification<Product> isActive() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("active"), true);
    }

    /**
     * Specification for featured products
     */
    public static Specification<Product> isFeatured() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("featured"), true);
    }

    /**
     * Specification for products in a category
     */
    public static Specification<Product> inCategory(Long categoryId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("category").get("id"), categoryId);
    }

    /**
     * Specification for products by brand
     */
    public static Specification<Product> byBrand(String brand) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(criteriaBuilder.lower(root.get("brand")), brand.toLowerCase());
    }

    /**
     * Specification for products within price range
     */
    public static Specification<Product> inPriceRange(java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}