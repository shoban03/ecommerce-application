package com.ecommerce.cart.controller;

import com.ecommerce.cart.dto.CartItemRequest;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Cart Management", description = "APIs for managing shopping carts")
public class CartController {

    private final CartService cartService;

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get cart", description = "Get cart for a user")
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        log.info("REST request to get cart for user ID: {}", userId);

        CartResponse response = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/user/{userId}/items")
    @Operation(summary = "Add item to cart", description = "Add a product to the cart")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Valid @RequestBody CartItemRequest request) {
        log.info("REST request to add item to cart for user ID: {}", userId);

        CartResponse response = cartService.addItemToCart(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", response));
    }

    @PutMapping("/user/{userId}/items/{itemId}")
    @Operation(summary = "Update cart item", description = "Update quantity of a cart item")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Cart Item ID") @PathVariable Long itemId,
            @Parameter(description = "New quantity") @RequestParam Integer quantity) {
        log.info("REST request to update cart item ID: {} for user ID: {}", itemId, userId);

        CartResponse response = cartService.updateCartItem(userId, itemId, quantity);
        return ResponseEntity.ok(ApiResponse.success("Cart item updated", response));
    }

    @DeleteMapping("/user/{userId}/items/{itemId}")
    @Operation(summary = "Remove cart item", description = "Remove an item from the cart")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @Parameter(description = "User ID") @PathVariable Long userId,
            @Parameter(description = "Cart Item ID") @PathVariable Long itemId) {
        log.info("REST request to remove cart item ID: {} for user ID: {}", itemId, userId);

        CartResponse response = cartService.removeItemFromCart(userId, itemId);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", response));
    }

    @DeleteMapping("/user/{userId}")
    @Operation(summary = "Clear cart", description = "Remove all items from the cart")
    public ResponseEntity<ApiResponse<Void>> clearCart(
            @Parameter(description = "User ID") @PathVariable Long userId) {
        log.info("REST request to clear cart for user ID: {}", userId);

        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponse.success("Cart cleared successfully", null));
    }
}
