package com.swa.common_messaging.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponseEvent {
    private String requestId;
    private boolean success;
    private String message;
    private Object data; // có thể là OrderDto, Statistics, ...
}

