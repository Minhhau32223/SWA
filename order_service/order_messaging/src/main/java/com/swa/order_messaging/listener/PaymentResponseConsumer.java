package com.swa.order_messaging.listener;

import com.swa.order_application_service.ports.input.service.OrderApplicationService;
import com.swa.order_messaging.dto.PaymentResponseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentResponseConsumer {

    private final OrderApplicationService orderApplicationService;

    @KafkaListener(
            topics = "payment_succeed",
            groupId = "order-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumePaymentSucceed(@Payload PaymentResponseEvent event) {
        log.info("Received payment_succeed event for order id: {}", event.getPayment().getOrderId().getValue());
        try {
            UUID orderId = event.getPayment().getOrderId().getValue();
            orderApplicationService.payOrder(orderId);
            log.info("Order {} marked as PAID successfully", orderId);
        } catch (Exception e) {
            log.error("Failed to process payment_succeed event for order: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(
            topics = "payment_failed",
            groupId = "order-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumePaymentFailed(@Payload PaymentResponseEvent event) {
        log.info("Received payment_failed event for order id: {}", event.getPayment().getOrderId().getValue());
        try {
            UUID orderId = event.getPayment().getOrderId().getValue();
            // User requested to cancel order or keep pending. We will cancel it if failed.
            // Wait, let's just cancel it with the reason if we can get it from the event, else a generic message.
            orderApplicationService.cancelOrder(orderId, "Payment failed");
            log.info("Order {} marked as CANCELLED successfully", orderId);
        } catch (Exception e) {
            log.error("Failed to process payment_failed event for order: {}", e.getMessage(), e);
        }
    }
}
