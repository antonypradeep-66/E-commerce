package com.pradeepcodes.ecommerce.controller;

import com.pradeepcodes.ecommerce.dto.cart.AddCartItemRequest;
import com.pradeepcodes.ecommerce.dto.cart.CartResponse;
import com.pradeepcodes.ecommerce.dto.cart.UpdateCartItemRequest;
import com.pradeepcodes.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    public CartResponse addItem(
            @RequestParam Long userId,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return cartService.addItem(userId, request);
    }

    @GetMapping
    public CartResponse getCart(
            @RequestParam Long userId
    ) {
        return cartService.getCart(userId);
    }

    @PutMapping("/items/{itemId}")
    public CartResponse updateItem(
            @RequestParam Long userId,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return cartService.updateItem(
                userId,
                itemId,
                request
        );
    }

    @DeleteMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(
            @RequestParam Long userId,
            @PathVariable Long itemId
    ) {
        cartService.removeItem(userId, itemId);
    }
}
