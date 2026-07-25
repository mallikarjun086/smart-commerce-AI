package com.smartcommerce.order_recovery_system.statemachine;

import com.smartcommerce.order_recovery_system.entity.Order;
import com.smartcommerce.order_recovery_system.enums.OrderEvent;
import com.smartcommerce.order_recovery_system.enums.OrderState;
import com.smartcommerce.order_recovery_system.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.support.StateMachineInterceptorAdapter;
import org.springframework.statemachine.transition.Transition;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@SuppressWarnings("null")
public class OrderStateMachineInterceptor extends StateMachineInterceptorAdapter<OrderState, OrderEvent> {

    private final OrderRepository orderRepository;

    @Override
    public void preStateChange(State<OrderState, OrderEvent> state, Message<OrderEvent> message,
                               Transition<OrderState, OrderEvent> transition, StateMachine<OrderState, OrderEvent> stateMachine,
                               StateMachine<OrderState, OrderEvent> rootStateMachine) {
        
        Optional.ofNullable(message).ifPresent(msg -> {
            Optional.ofNullable(Long.class.cast(msg.getHeaders().getOrDefault("order_id", -1L)))
                    .ifPresent(orderId -> {
                        Order order = orderRepository.findById(orderId).orElseThrow();
                        order.setState(state.getId());
                        orderRepository.save(order);
                    });
        });
    }
}
