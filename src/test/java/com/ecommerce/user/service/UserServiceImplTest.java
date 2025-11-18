package com.ecommerce.user.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.dto.AddressResponse;
import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.mapper.UserMapper;
import com.ecommerce.user.model.Address;
import com.ecommerce.user.model.User;
import com.ecommerce.user.repository.AddressRepository;
import com.ecommerce.user.repository.UserRepository;
import com.ecommerce.user.service.impl.UserServiceImpl;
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
 * Unit tests for UserServiceImpl
 * Tests business logic in isolation using mocks
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("User Service Tests")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private UserRequest userRequest;
    private UserResponse userResponse;
    private Address testAddress;
    private AddressRequest addressRequest;
    private AddressResponse addressResponse;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .name("Test User")
                .phone("1234567890")
                .addresses(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        userRequest = UserRequest.builder()
                .email("test@example.com")
                .name("Test User")
                .phone("1234567890")
                .build();

        userResponse = UserResponse.builder()
                .id(1L)
                .email("test@example.com")
                .name("Test User")
                .phone("1234567890")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testAddress = Address.builder()
                .id(1L)
                .user(testUser)
                .street("123 Test St")
                .city("Test City")
                .state("Test State")
                .country("Test Country")
                .postalCode("12345")
                .isDefault(true)
                .build();

        addressRequest = AddressRequest.builder()
                .street("123 Test St")
                .city("Test City")
                .state("Test State")
                .country("Test Country")
                .postalCode("12345")
                .isDefault(true)
                .build();

        addressResponse = AddressResponse.builder()
                .id(1L)
                .street("123 Test St")
                .city("Test City")
                .state("Test State")
                .country("Test Country")
                .postalCode("12345")
                .isDefault(true)
                .build();
    }

    @Test
    @DisplayName("Should create user successfully")
    void shouldCreateUserSuccessfully() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhone(anyString())).thenReturn(false);
        when(userMapper.toEntity(any(UserRequest.class))).thenReturn(testUser);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userMapper.toResponse(any(User.class))).thenReturn(userResponse);

        // When
        UserResponse result = userService.createUser(userRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo(userRequest.getEmail());
        assertThat(result.getName()).isEqualTo(userRequest.getName());

        verify(userRepository).existsByEmail(userRequest.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void shouldThrowExceptionWhenEmailExists() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.createUser(userRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when phone already exists")
    void shouldThrowExceptionWhenPhoneExists() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhone(anyString())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.createUser(userRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Phone number already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should get user by ID successfully")
    void shouldGetUserByIdSuccessfully() {
        // Given
        when(userRepository.findByIdWithAddresses(anyLong())).thenReturn(Optional.of(testUser));
        when(userMapper.toResponse(any(User.class))).thenReturn(userResponse);

        // When
        UserResponse result = userService.getUserById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(userRepository).findByIdWithAddresses(1L);
    }

    @Test
    @DisplayName("Should throw exception when user not found by ID")
    void shouldThrowExceptionWhenUserNotFoundById() {
        // Given
        when(userRepository.findByIdWithAddresses(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.getUserById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");

        verify(userRepository).findByIdWithAddresses(1L);
    }

    @Test
    @DisplayName("Should get user by email successfully")
    void shouldGetUserByEmailSuccessfully() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(userMapper.toResponse(any(User.class))).thenReturn(userResponse);

        // When
        UserResponse result = userService.getUserByEmail("test@example.com");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("test@example.com");

        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    @DisplayName("Should get all users with pagination")
    void shouldGetAllUsersWithPagination() {
        // Given
        List<User> users = Arrays.asList(testUser);
        Page<User> userPage = new PageImpl<>(users);
        Pageable pageable = PageRequest.of(0, 10);

        when(userRepository.findAll(any(Pageable.class))).thenReturn(userPage);
        when(userMapper.toResponse(any(User.class))).thenReturn(userResponse);

        // When
        Page<UserResponse> result = userService.getAllUsers(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);

        verify(userRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Should update user successfully")
    void shouldUpdateUserSuccessfully() {
        // Given
        // User exists with same email and phone (no uniqueness check needed)
        testUser.setEmail(userRequest.getEmail());
        testUser.setPhone(userRequest.getPhone());

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userMapper.toResponse(any(User.class))).thenReturn(userResponse);
        doNothing().when(userMapper).updateEntityFromRequest(any(), any());

        // When
        UserResponse result = userService.updateUser(1L, userRequest);

        // Then
        assertThat(result).isNotNull();

        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should delete user successfully")
    void shouldDeleteUserSuccessfully() {
        // Given
        when(userRepository.existsById(anyLong())).thenReturn(true);
        doNothing().when(userRepository).deleteById(anyLong());

        // When
        userService.deleteUser(1L);

        // Then
        verify(userRepository).existsById(1L);
        verify(userRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should add address successfully")
    void shouldAddAddressSuccessfully() {
        // Given
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(userMapper.toAddressEntity(any(AddressRequest.class))).thenReturn(testAddress);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userMapper.toAddressResponse(any(Address.class))).thenReturn(addressResponse);

        // When
        AddressResponse result = userService.addAddress(1L, addressRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStreet()).isEqualTo(addressRequest.getStreet());

        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should get user addresses successfully")
    void shouldGetUserAddressesSuccessfully() {
        // Given
        List<Address> addresses = Arrays.asList(testAddress);
        when(userRepository.existsById(anyLong())).thenReturn(true);
        when(addressRepository.findByUserId(anyLong())).thenReturn(addresses);
        when(userMapper.toAddressResponseList(anyList())).thenReturn(Arrays.asList(addressResponse));

        // When
        List<AddressResponse> result = userService.getUserAddresses(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);

        verify(addressRepository).findByUserId(1L);
    }

    @Test
    @DisplayName("Should update address successfully")
    void shouldUpdateAddressSuccessfully() {
        // Given
        when(userRepository.existsById(anyLong())).thenReturn(true);
        when(addressRepository.findById(anyLong())).thenReturn(Optional.of(testAddress));
        when(addressRepository.findByUserId(anyLong())).thenReturn(Arrays.asList(testAddress));
        when(addressRepository.save(any(Address.class))).thenReturn(testAddress);
        when(userMapper.toAddressResponse(any(Address.class))).thenReturn(addressResponse);

        // When
        AddressResponse result = userService.updateAddress(1L, 1L, addressRequest);

        // Then
        assertThat(result).isNotNull();

        verify(addressRepository).findById(1L);
        verify(addressRepository).save(any(Address.class));
    }

    @Test
    @DisplayName("Should delete address successfully")
    void shouldDeleteAddressSuccessfully() {
        // Given
        when(userRepository.existsById(anyLong())).thenReturn(true);
        when(addressRepository.findById(anyLong())).thenReturn(Optional.of(testAddress));
        doNothing().when(addressRepository).delete(any(Address.class));

        // When
        userService.deleteAddress(1L, 1L);

        // Then
        verify(addressRepository).findById(1L);
        verify(addressRepository).delete(any(Address.class));
    }

    @Test
    @DisplayName("Should throw exception when deleting address that doesn't belong to user")
    void shouldThrowExceptionWhenDeletingAddressNotBelongingToUser() {
        // Given
        User differentUser = User.builder().id(2L).build();
        testAddress.setUser(differentUser);

        when(userRepository.existsById(anyLong())).thenReturn(true);
        when(addressRepository.findById(anyLong())).thenReturn(Optional.of(testAddress));

        // When & Then
        assertThatThrownBy(() -> userService.deleteAddress(1L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Address does not belong to the user");

        verify(addressRepository, never()).delete(any(Address.class));
    }
}