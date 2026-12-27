package com.pradeepcodes.ecommerce.repository;

import com.pradeepcodes.ecommerce.entity.Cart;
import com.pradeepcodes.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
