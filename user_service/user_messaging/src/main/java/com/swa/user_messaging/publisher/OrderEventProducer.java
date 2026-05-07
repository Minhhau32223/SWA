package com.swa.user_messaging.publisher;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swa.common_messaging.dto.request.OrderRequestEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void send(String action, UUID orderId, Object payload, String requestId) {
        try {
            if (payload != null) {
                objectMapper.writeValueAsString(payload);
            }
        } catch (Exception ignored) {
        }

        try {
            OrderRequestEvent event = OrderRequestEvent.builder()
                    .requestId(requestId)
                    .action(action)
                    .id(orderId)
                    .payload(payload)
                    .build();

            kafkaTemplate.send("order-request", event).whenComplete((result, ex) -> {
                if (ex != null) {
                    throw new RuntimeException("Kafka send failed: " + ex.getMessage(), ex);
                }
            });

        } catch (Exception e) {
            throw new RuntimeException("Failed to send order request: " + e.getMessage(), e);
        }
    }
}
