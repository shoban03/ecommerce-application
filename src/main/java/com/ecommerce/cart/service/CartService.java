package com.ecommerce.cart.service;

import com.ecommerce.cart.dto.CartItemRequest;
import com.ecommerce.cart.dto.CartResponse;

public interface CartService {

    CartResponse getCartByUserId(Long userId);

    CartResponse addItemToCart(Long userId, CartItemRequest request);

    CartResponse updateCartItem(Long userId, Long itemId, Integer quantity);

    CartResponse removeItemFromCart(Long userId, Long itemId);

    void clearCart(Long userId);

    CartResponse mergeCart(Long userId, CartResponse guestCart);
}