package com.ecommerce.user.mapper;

import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.dto.AddressResponse;
import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.model.Address;
import com.ecommerce.user.model.User;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for User and Address entities
 * Provides automatic mapping between entities and DTOs
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    /**
     * Convert User entity to UserResponse DTO
     */
    @Mapping(target = "addresses", source = "addresses")
    UserResponse toResponse(User user);

    /**
     * Convert list of User entities to list of UserResponse DTOs
     */
    List<UserResponse> toResponseList(List<User> users);

    /**
     * Convert UserRequest DTO to User entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "addresses", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(UserRequest request);

    /**
     * Update existing User entity from UserRequest DTO
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "addresses", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(UserRequest request, @MappingTarget User user);

    /**
     * Convert Address entity to AddressResponse DTO
     */
    @Mapping(target = "id", source = "id")
    AddressResponse toAddressResponse(Address address);

    /**
     * Convert list of Address entities to list of AddressResponse DTOs
     */
    List<AddressResponse> toAddressResponseList(List<Address> addresses);

    /**
     * Convert AddressRequest DTO to Address entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Address toAddressEntity(AddressRequest request);
}