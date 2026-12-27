package com.pradeepcodes.ecommerce.repository;

import com.pradeepcodes.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
