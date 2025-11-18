package com.ecommerce.product.mapper;

import com.ecommerce.product.dto.CategoryRequest;
import com.ecommerce.product.dto.CategoryResponse;
import com.ecommerce.product.model.Category;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Category entity
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    /**
     * Convert Category entity to CategoryResponse DTO
     */
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.name")
    @Mapping(target = "productCount", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Named("toResponse")
    CategoryResponse toResponse(Category category);

    /**
     * Convert Category entity to CategoryResponse with children
     */
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.name")
    @Mapping(target = "productCount", ignore = true)
    @Mapping(target = "children", source = "children", qualifiedByName = "toResponse")
    CategoryResponse toResponseWithChildren(Category category);

    /**
     * Convert list of Category entities to list of CategoryResponse DTOs
     */
    @IterableMapping(qualifiedByName = "toResponse")
    List<CategoryResponse> toResponseList(List<Category> categories);

    /**
     * Convert CategoryRequest DTO to Category entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "products", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Category toEntity(CategoryRequest request);

    /**
     * Update existing Category entity from CategoryRequest DTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "products", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(CategoryRequest request, @MappingTarget Category category);
}