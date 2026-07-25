package com.smartcommerce.order_recovery_system.saga;

import com.smartcommerce.order_recovery_system.entity.Order;
import com.smartcommerce.order_recovery_system.entity.RecoveryLog;
import com.smartcommerce.order_recovery_system.enums.OrderEvent;
import com.smartcommerce.order_recovery_system.enums.OrderState;
import com.smartcommerce.order_recovery_system.repository.OrderRepository;
import com.smartcommerce.order_recovery_system.repository.RecoveryLogRepository;
import com.smartcommerce.order_recovery_system.statemachine.OrderStateMachineInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class OrderSagaService {

    private final OrderRepository orderRepository;
    private final StateMachineFactory<OrderState, OrderEvent> stateMachineFactory;
    private final OrderStateMachineInterceptor orderStateMachineInterceptor;
    private final RecoveryLogRepository recoveryLogRepository;

    @Transactional
    public Order newOrder(Order order) {
        order.setState(OrderState.NEW);
        return orderRepository.save(order);
    }

    @Transactional
    public StateMachine<OrderState, OrderEvent> processPayment(Long orderId) {
        StateMachine<OrderState, OrderEvent> sm = build(orderId);
        sendEvent(orderId, sm, OrderEvent.PROCESS_PAYMENT);
        return sm;
    }

    @Transactional
    public StateMachine<OrderState, OrderEvent> paymentFailed(Long orderId, String reason) {
        StateMachine<OrderState, OrderEvent> sm = build(orderId);
        sendEvent(orderId, sm, OrderEvent.PAYMENT_FAILURE);
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setFailureReason(reason);
        orderRepository.save(order);
        
        RecoveryLog log = RecoveryLog.builder()
            .orderId(orderId)
            .actionTaken("Logged Payment Failure")
            .result("Failed due to " + reason)
            .build();
        recoveryLogRepository.save(log);
        
        return sm;
    }
    
    @Transactional
    public StateMachine<OrderState, OrderEvent> recoverPayment(Long orderId) {
        StateMachine<OrderState, OrderEvent> sm = build(orderId);
        sendEvent(orderId, sm, OrderEvent.TRIGGER_RECOVERY);
        
        RecoveryLog log = RecoveryLog.builder()
            .orderId(orderId)
            .actionTaken("Triggered Payment Recovery")
            .result("Recovery Initiated")
            .build();
        recoveryLogRepository.save(log);
        return sm;
    }

    private void sendEvent(Long orderId, StateMachine<OrderState, OrderEvent> sm, OrderEvent event) {
        Message<OrderEvent> msg = MessageBuilder.withPayload(event)
                .setHeader("order_id", orderId)
                .build();
        // Since Spring Statemachine 3.x, sendEvent is reactive, we need to subscribe or block
        sm.sendEvent(reactor.core.publisher.Mono.just(msg)).blockLast();
    }

    private StateMachine<OrderState, OrderEvent> build(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        StateMachine<OrderState, OrderEvent> sm = stateMachineFactory.getStateMachine(Long.toString(order.getId()));
        sm.stopReactively().block();
        sm.getStateMachineAccessor()
                .doWithAllRegions(sma -> {
                    sma.addStateMachineInterceptor(orderStateMachineInterceptor);
                    sma.resetStateMachineReactively(new DefaultStateMachineContext<>(order.getState(), null, null, null)).block();
                });
        sm.startReactively().block();
        return sm;
    }
}
