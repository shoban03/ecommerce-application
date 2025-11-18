package com.ecommerce.product.mapper;

import com.ecommerce.product.dto.ProductImageRequest;
import com.ecommerce.product.dto.ProductImageResponse;
import com.ecommerce.product.model.ProductImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for ProductImage entity
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductImageMapper {

    /**
     * Convert ProductImage entity to ProductImageResponse DTO
     */
    ProductImageResponse toResponse(ProductImage productImage);

    /**
     * Convert list of ProductImage entities to list of ProductImageResponse DTOs
     */
    List<ProductImageResponse> toResponseList(List<ProductImage> productImages);

    /**
     * Convert ProductImageRequest DTO to ProductImage entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    ProductImage toEntity(ProductImageRequest request);

    /**
     * Convert list of ProductImageRequest DTOs to list of ProductImage entities
     */
    List<ProductImage> toEntityList(List<ProductImageRequest> requests);
}