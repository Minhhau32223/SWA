package com.swa.common_messaging.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderRequestEvent {
    private String requestId;
    private String action; // "CREATE", "UPDATE", "GET", "STATISTICS", "APPLY_VOUCHER", "RATE", "APPROVE"
    private UUID id;
    private Object payload;
}
