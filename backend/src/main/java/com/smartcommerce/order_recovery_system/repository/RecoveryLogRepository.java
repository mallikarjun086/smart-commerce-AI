package com.smartcommerce.order_recovery_system.repository;

import com.smartcommerce.order_recovery_system.entity.RecoveryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecoveryLogRepository extends JpaRepository<RecoveryLog, Long> {
    List<RecoveryLog> findByOrderId(Long orderId);
}
