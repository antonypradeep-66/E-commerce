package com.pradeepcodes.ecommerce.service;


import com.pradeepcodes.ecommerce.dto.cart.AddCartItemRequest;
import com.pradeepcodes.ecommerce.dto.cart.CartItemResponse;
import com.pradeepcodes.ecommerce.dto.cart.CartResponse;
import com.pradeepcodes.ecommerce.dto.cart.UpdateCartItemRequest;
import com.pradeepcodes.ecommerce.entity.Cart;
import com.pradeepcodes.ecommerce.entity.CartItem;
import com.pradeepcodes.ecommerce.entity.Product;
import com.pradeepcodes.ecommerce.entity.User;
import com.pradeepcodes.ecommerce.exception.ResourceNotFoundException;
import com.pradeepcodes.ecommerce.repository.CartItemRepository;
import com.pradeepcodes.ecommerce.repository.CartRepository;
import com.pradeepcodes.ecommerce.repository.ProductRepository;
import com.pradeepcodes.ecommerce.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public CartResponse addItem(Long userId, AddCartItemRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found: " + userId
                        )
                );

        Product product = productRepository.findById(
                request.productId()
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Product not found: " + request.productId()
                )
        );

        if (request.quantity() > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "Insufficient stock"
            );
        }

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {

                    Cart newCart = new Cart();
                    newCart.setUser(user);

                    return cartRepository.save(newCart);
                });

        Optional<CartItem> existingItem =
                cartItemRepository.findByCartIdAndProductId(
                        cart.getId(),
                        product.getId()
                );

        if (existingItem.isPresent()) {

            CartItem cartItem = existingItem.get();

            int newQuantity =
                    cartItem.getQuantity() + request.quantity();

            if (newQuantity > product.getStockQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock"
                );
            }

            cartItem.setQuantity(newQuantity);

        } else {

            CartItem cartItem = new CartItem();

            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.quantity());

            cartItemRepository.save(cartItem);
        }

        return toResponse(cart);
    }

    //@Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart not found for user: " + userId
                        )
                );

        return toResponse(cart);
    }

    public CartResponse updateItem(
            Long userId,
            Long itemId,
            UpdateCartItemRequest request
    ) {

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found: " + itemId
                        )
                );

        if (!cartItem.getCart()
                .getUser()
                .getId()
                .equals(userId)) {

            throw new ResourceNotFoundException(
                    "Cart item does not belong to this user"
            );
        }

        Product product = cartItem.getProduct();

        if (request.quantity() > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "Insufficient stock"
            );
        }

        cartItem.setQuantity(request.quantity());

        return toResponse(cartItem.getCart());
    }

    public void removeItem(
            Long userId,
            Long itemId
    ) {

        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found: " + itemId
                        )
                );

        if (!cartItem.getCart()
                .getUser()
                .getId()
                .equals(userId)) {

            throw new ResourceNotFoundException(
                    "Cart item does not belong to this user"
            );
        }

        cartItemRepository.delete(cartItem);
    }

    private CartResponse toResponse(Cart cart) {

        List<CartItemResponse> items =
                cart.getItems()
                        .stream()
                        .map(item -> {

                            BigDecimal subtotal =
                                    item.getProduct()
                                            .getPrice()
                                            .multiply(
                                                    BigDecimal.valueOf(
                                                            item.getQuantity()
                                                    )
                                            );

                            return new CartItemResponse(
                                    item.getId(),
                                    item.getProduct().getId(),
                                    item.getProduct().getName(),
                                    item.getProduct().getPrice(),
                                    item.getQuantity(),
                                    subtotal
                            );
                        })
                        .toList();

        BigDecimal total = items.stream()
                .map(CartItemResponse::subtotal)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        return new CartResponse(
                cart.getId(),
                items,
                total
        );
    }

}