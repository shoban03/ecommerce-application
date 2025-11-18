package com.ecommerce.product.mapper;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.model.Product;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Product entity
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {ProductImageMapper.class}
)
public interface ProductMapper {

    /**
     * Convert Product entity to ProductResponse DTO
     */
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "images", source = "images")
    @Mapping(target = "primaryImage", expression = "java(product.getPrimaryImage() != null ? productImageMapper.toResponse(product.getPrimaryImage()) : null)")
    @Mapping(target = "stockQuantity", ignore = true)
    ProductResponse toResponse(Product product, @Context ProductImageMapper productImageMapper);

    /**
     * Convert Product entity to ProductResponse DTO (without context)
     */
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "images", source = "images")
    @Mapping(target = "primaryImage", ignore = true)
    @Mapping(target = "stockQuantity", ignore = true)
    ProductResponse toResponse(Product product);

    /**
     * Convert list of Product entities to list of ProductResponse DTOs
     */
    List<ProductResponse> toResponseList(List<Product> products);

    /**
     * Convert ProductRequest DTO to Product entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product toEntity(ProductRequest request);

    /**
     * Update existing Product entity from ProductRequest DTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(ProductRequest request, @MappingTarget Product product);
}