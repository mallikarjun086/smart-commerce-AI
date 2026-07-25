package com.smartcommerce.order_recovery_system.statemachine;

import com.smartcommerce.order_recovery_system.enums.OrderEvent;
import com.smartcommerce.order_recovery_system.enums.OrderState;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;

import java.util.EnumSet;

@Configuration
@EnableStateMachineFactory
public class OrderStateMachineConfig extends EnumStateMachineConfigurerAdapter<OrderState, OrderEvent> {

    @Override
    public void configure(StateMachineStateConfigurer<OrderState, OrderEvent> states) throws Exception {
        states
            .withStates()
            .initial(OrderState.NEW)
            .states(EnumSet.allOf(OrderState.class))
            .end(OrderState.DELIVERED)
            .end(OrderState.CANCELLED)
            .end(OrderState.RECOVERED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<OrderState, OrderEvent> transitions) throws Exception {
        transitions
            .withExternal().source(OrderState.NEW).target(OrderState.PAYMENT_PENDING).event(OrderEvent.PROCESS_PAYMENT)
            .and()
            .withExternal().source(OrderState.PAYMENT_PENDING).target(OrderState.INVENTORY_ALLOCATED).event(OrderEvent.PAYMENT_SUCCESS)
            .and()
            .withExternal().source(OrderState.PAYMENT_PENDING).target(OrderState.PAYMENT_FAILED).event(OrderEvent.PAYMENT_FAILURE)
            .and()
            .withExternal().source(OrderState.PAYMENT_FAILED).target(OrderState.PAYMENT_PENDING).event(OrderEvent.TRIGGER_RECOVERY)
            .and()
            .withExternal().source(OrderState.PAYMENT_FAILED).target(OrderState.CANCELLED).event(OrderEvent.CANCEL_ORDER)
            .and()
            .withExternal().source(OrderState.INVENTORY_ALLOCATED).target(OrderState.SHIPPED).event(OrderEvent.SHIP_ORDER)
            .and()
            .withExternal().source(OrderState.SHIPPED).target(OrderState.DELIVERED).event(OrderEvent.DELIVER_ORDER);
    }
}
