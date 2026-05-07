package com.swa.user_container.rest;

import com.swa.common_messaging.dto.response.OrderResponseEvent;
import com.swa.user_application_service.dto.request.CreateOrderCommand;
import com.swa.user_messaging.dto.response.ResponseManager;
import com.swa.user_messaging.publisher.OrderEventProducer;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderEventProducer producer;
    private final ResponseManager responseManager;

    private static final long REQUEST_TIMEOUT = 30;
    private static final TimeUnit TIMEOUT_UNIT = TimeUnit.SECONDS;

    @PostMapping
    public ResponseEntity<?> createOrder(
            @Valid @RequestBody CreateOrderCommand createOrderCommand,
            @RequestHeader("X-User-Id") UUID userId
    ) {
        String requestId = UUID.randomUUID().toString();
        try {
            CompletableFuture<OrderResponseEvent> future = responseManager.registerRequest(requestId);
            producer.send("CREATE", userId, createOrderCommand, requestId);
            OrderResponseEvent response = future.get(REQUEST_TIMEOUT, TIMEOUT_UNIT);
            if (response.isSuccess()) {
                return ResponseEntity.status(HttpStatus.CREATED).body(response.getData());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getMessage());
        } catch (TimeoutException e) {
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                    .body("Order service timeout - please try again");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Request interrupted");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal error: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(
            @PathVariable UUID id,
            @RequestBody List<CreateOrderCommand.OrderItemDto> items
    ) {
        String requestId = UUID.randomUUID().toString();
        try {
            CompletableFuture<OrderResponseEvent> future = responseManager.registerRequest(requestId);
            producer.send("UPDATE", id, items, requestId);
            OrderResponseEvent response = future.get(REQUEST_TIMEOUT, TIMEOUT_UNIT);
            if (response.isSuccess()) {
                return ResponseEntity.ok(response.getData());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getMessage());
        } catch (TimeoutException e) {
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                    .body("Order service timeout");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> getOrders(@RequestHeader("X-User-Id") UUID userId) {
        String requestId = UUID.randomUUID().toString();
        try {
            CompletableFuture<OrderResponseEvent> future = responseManager.registerRequest(requestId);
            producer.send("GET", userId, null, requestId);
            OrderResponseEvent response = future.get(REQUEST_TIMEOUT, TIMEOUT_UNIT);
            if (response.isSuccess()) {
                return ResponseEntity.ok(response.getData());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getMessage());
        } catch (TimeoutException e) {
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                    .body("Order service timeout");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics() {
        String requestId = UUID.randomUUID().toString();
        try {
            CompletableFuture<OrderResponseEvent> future = responseManager.registerRequest(requestId);
            producer.send("STATISTICS", null, null, requestId);
            OrderResponseEvent response = future.get(REQUEST_TIMEOUT, TIMEOUT_UNIT);
            if (response.isSuccess()) {
                return ResponseEntity.ok(response.getData());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getMessage());
        } catch (TimeoutException e) {
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                    .body("Order service timeout");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/voucher")
    public ResponseEntity<?> applyVoucher(
            @PathVariable UUID id,
            @RequestParam String code
    ) {
        String requestId = UUID.randomUUID().toString();
        try {
            CompletableFuture<OrderResponseEvent> future = responseManager.registerRequest(requestId);
            Map<String, String> payload = Map.of("code", code);
            producer.send("APPLY_VOUCHER", id, payload, requestId);
            OrderResponseEvent response = future.get(REQUEST_TIMEOUT, TIMEOUT_UNIT);
            if (response.isSuccess()) {
                return ResponseEntity.ok(response.getData());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getMessage());
        } catch (TimeoutException e) {
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                    .body("Order service timeout");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/rate")
    public ResponseEntity<?> rateOrder(
            @PathVariable UUID id,
            @RequestParam int rating
    ) {
        String requestId = UUID.randomUUID().toString();
        try {
            CompletableFuture<OrderResponseEvent> future = responseManager.registerRequest(requestId);
            Map<String, Integer> payload = Map.of("rating", rating);
            producer.send("RATE", id, payload, requestId);
            OrderResponseEvent response = future.get(REQUEST_TIMEOUT, TIMEOUT_UNIT);
            if (response.isSuccess()) {
                return ResponseEntity.ok(response.getData());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getMessage());
        } catch (TimeoutException e) {
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                    .body("Order service timeout");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approveOrder(@PathVariable UUID id) {
        String requestId = UUID.randomUUID().toString();
        try {
            CompletableFuture<OrderResponseEvent> future = responseManager.registerRequest(requestId);
            producer.send("APPROVE", id, null, requestId);
            OrderResponseEvent response = future.get(REQUEST_TIMEOUT, TIMEOUT_UNIT);
            if (response.isSuccess()) {
                return ResponseEntity.ok(response.getData());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getMessage());
        } catch (TimeoutException e) {
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                    .body("Order service timeout");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
}
