package com.smartcommerce.order_recovery_system.repository;

import com.smartcommerce.order_recovery_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
