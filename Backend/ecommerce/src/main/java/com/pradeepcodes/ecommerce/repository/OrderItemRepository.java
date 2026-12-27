package com.pradeepcodes.ecommerce.repository;

import com.pradeepcodes.ecommerce.entity.Cart;
import com.pradeepcodes.ecommerce.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
