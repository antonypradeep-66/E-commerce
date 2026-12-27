package com.pradeepcodes.ecommerce.repository;

import com.pradeepcodes.ecommerce.entity.Cart;
import com.pradeepcodes.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserId(Long userId);
}
