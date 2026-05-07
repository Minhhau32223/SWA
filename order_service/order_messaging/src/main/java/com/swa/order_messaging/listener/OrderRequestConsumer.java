package com.swa.order_messaging.listener;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swa.common_messaging.dto.request.OrderRequestEvent;
import com.swa.common_messaging.dto.response.OrderResponseEvent;
import com.swa.order_application_service.dto.request.CreateOrderCommand;
import com.swa.order_application_service.ports.input.service.OrderApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderRequestConsumer {

    private final OrderApplicationService orderService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(
            topics = "order-request",
            groupId = "order-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(@Payload OrderRequestEvent event) {
        try {
            Object result = processAction(event);
            sendSuccessResponse(event.getRequestId(), result);
        } catch (Exception e) {
            sendErrorResponse(event.getRequestId(), e.getMessage());
        }
    }

    private Object processAction(OrderRequestEvent event) {
        return switch (event.getAction()) {
            case "CREATE" -> {
                CreateOrderCommand command = objectMapper.convertValue(
                        event.getPayload(), CreateOrderCommand.class
                );
                command.setCustomerId(event.getId());
                yield orderService.createOrder(command);
            }
            case "UPDATE" -> {
                List<CreateOrderCommand.OrderItemDto> items = objectMapper.convertValue(
                        event.getPayload(), new TypeReference<>() {}
                );
                orderService.updateOrder(event.getId(), items);
                yield "Order updated successfully";
            }
            case "GET" -> orderService.getOrdersByCustomer(event.getId());
            case "STATISTICS" -> orderService.getStatistics();
            case "APPLY_VOUCHER" -> {
                Map<String, String> voucher = objectMapper.convertValue(
                        event.getPayload(), new TypeReference<>() {}
                );
                orderService.applyVoucher(event.getId(), voucher.get("code"));
                yield "Voucher applied successfully";
            }
            case "RATE" -> {
                Map<String, Integer> rating = objectMapper.convertValue(
                        event.getPayload(), new TypeReference<>() {}
                );
                orderService.rateOrder(event.getId(), rating.get("rating"));
                yield "Order rated successfully";
            }
            case "APPROVE" -> {
                orderService.approveOrder(event.getId());
                yield "Order approved successfully";
            }
            default -> throw new IllegalArgumentException("Unknown action: " + event.getAction());
        };
    }

    private void sendSuccessResponse(String requestId, Object result) {
        try {
            kafkaTemplate.send("order-response", OrderResponseEvent.builder()
                    .requestId(requestId)
                    .success(true)
                    .message("OK")
                    .data(result)
                    .build());
        } catch (Exception ignored) {
        }
    }

    private void sendErrorResponse(String requestId, String errorMessage) {
        try {
            kafkaTemplate.send("order-response", OrderResponseEvent.builder()
                    .requestId(requestId)
                    .success(false)
                    .message(errorMessage)
                    .build());
        } catch (Exception ignored) {
        }
    }
}
