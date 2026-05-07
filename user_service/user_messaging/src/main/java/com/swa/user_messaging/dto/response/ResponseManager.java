package com.swa.user_messaging.dto.response;

import com.swa.common_messaging.dto.response.OrderResponseEvent;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class ResponseManager {

    private final ConcurrentHashMap<String, CompletableFuture<OrderResponseEvent>> pendingRequests = new ConcurrentHashMap<>();
    private static final long TIMEOUT_DURATION = 30;
    private static final TimeUnit TIMEOUT_UNIT = TimeUnit.SECONDS;

    public CompletableFuture<OrderResponseEvent> registerRequest(String requestId) {
        CompletableFuture<OrderResponseEvent> future = new CompletableFuture<>();
        pendingRequests.put(requestId, future);

        future.orTimeout(TIMEOUT_DURATION, TIMEOUT_UNIT)
                .exceptionally(ex -> {
                    pendingRequests.remove(requestId);
                    return OrderResponseEvent.builder()
                            .requestId(requestId)
                            .success(false)
                            .message("Request timeout - Order service did not respond within " + TIMEOUT_DURATION + " seconds")
                            .build();
                });

        return future;
    }

    public void completeRequest(OrderResponseEvent response) {
        CompletableFuture<OrderResponseEvent> future = pendingRequests.remove(response.getRequestId());
        if (future != null && !future.isDone()) {
            future.complete(response);
        }
    }

    public int getPendingRequestCount() {
        return pendingRequests.size();
    }

    public void clearAll() {
        pendingRequests.forEach((id, future) -> {
            if (!future.isDone()) {
                future.complete(OrderResponseEvent.builder()
                        .requestId(id)
                        .success(false)
                        .message("Service shutdown")
                        .build());
            }
        });
        pendingRequests.clear();
    }
}
