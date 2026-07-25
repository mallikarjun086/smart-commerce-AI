package com.smartcommerce.order_recovery_system.enums;

public enum OrderState {
    NEW,
    PAYMENT_PENDING,
    PAYMENT_FAILED,
    INVENTORY_ALLOCATED,
    OUT_OF_STOCK,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    RECOVERED
}
