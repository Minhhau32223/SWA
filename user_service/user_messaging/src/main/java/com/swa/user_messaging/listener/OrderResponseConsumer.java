package com.swa.user_messaging.listener;

import com.swa.common_messaging.dto.response.OrderResponseEvent;
import com.swa.user_messaging.dto.response.ResponseManager;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderResponseConsumer {

    private final ResponseManager responseManager;

    @KafkaListener(
            topics = "order-response",
            groupId = "user-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(
            @Payload OrderResponseEvent response
    ) {
        try {
            responseManager.completeRequest(response);
        } catch (Exception ignored) {
        }
    }
}
