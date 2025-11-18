package com.ecommerce.user.service;

import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.dto.AddressResponse;
import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for User operations
 * Defines contract for user management business logic
 */
public interface UserService {

    /**
     * Create a new user
     *
     * @param request User creation request
     * @return Created user response
     */
    UserResponse createUser(UserRequest request);

    /**
     * Get user by ID
     *
     * @param id User ID
     * @return User response
     */
    UserResponse getUserById(Long id);

    /**
     * Get user by email
     *
     * @param email User email
     * @return User response
     */
    UserResponse getUserByEmail(String email);

    /**
     * Get all users with pagination
     *
     * @param pageable Pagination information
     * @return Page of user responses
     */
    Page<UserResponse> getAllUsers(Pageable pageable);

    /**
     * Update user
     *
     * @param id User ID
     * @param request Update request
     * @return Updated user response
     */
    UserResponse updateUser(Long id, UserRequest request);

    /**
     * Delete user
     *
     * @param id User ID
     */
    void deleteUser(Long id);

    /**
     * Add address to user
     *
     * @param userId User ID
     * @param request Address request
     * @return Created address response
     */
    AddressResponse addAddress(Long userId, AddressRequest request);

    /**
     * Get all addresses for a user
     *
     * @param userId User ID
     * @return List of addresses
     */
    List<AddressResponse> getUserAddresses(Long userId);

    /**
     * Update address
     *
     * @param userId User ID
     * @param addressId Address ID
     * @param request Address update request
     * @return Updated address response
     */
    AddressResponse updateAddress(Long userId, Long addressId, AddressRequest request);

    /**
     * Delete address
     *
     * @param userId User ID
     * @param addressId Address ID
     */
    void deleteAddress(Long userId, Long addressId);
}
