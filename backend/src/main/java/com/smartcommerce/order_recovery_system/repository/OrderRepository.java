package com.smartcommerce.order_recovery_system.repository;

import com.smartcommerce.order_recovery_system.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
