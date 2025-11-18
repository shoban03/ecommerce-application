package com.ecommerce.user.repository;

import com.ecommerce.user.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Address entity
 */
@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    /**
     * Find all addresses for a user
     *
     * @param userId User ID
     * @return List of addresses
     */
    List<Address> findByUserId(Long userId);

    /**
     * Find default address for a user
     *
     * @param userId User ID
     * @return List containing default address
     */
    List<Address> findByUserIdAndIsDefaultTrue(Long userId);
}