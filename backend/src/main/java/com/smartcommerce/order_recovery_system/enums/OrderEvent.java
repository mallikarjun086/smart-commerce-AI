package com.smartcommerce.order_recovery_system.enums;

public enum OrderEvent {
    PROCESS_PAYMENT,
    PAYMENT_SUCCESS,
    PAYMENT_FAILURE,
    ALLOCATE_INVENTORY,
    INVENTORY_SUCCESS,
    INVENTORY_FAILURE,
    SHIP_ORDER,
    DELIVER_ORDER,
    CANCEL_ORDER,
    TRIGGER_RECOVERY,
    RECOVERY_SUCCESS
}
