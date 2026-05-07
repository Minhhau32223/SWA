package com.swa.order_messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseEvent {
    private Payment payment;
    private String createdAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Payment {
        private IdWrapper paymentId;
        private IdWrapper orderId;
        private UUID customerId;
        private MoneyDto amount;
        private String status;
        private String paymentMethod;
        private Instant createdAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdWrapper {
        private UUID value;
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MoneyDto {
        private BigDecimal amount;
    }
}
