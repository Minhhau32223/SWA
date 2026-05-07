package com.swa.order_application_service.dto.request;

import com.swa.order_domain_core.entity.Order;

public record OrderCreatedEvent(Order order) {
    public OrderCreatedEvent {
        if (order == null) {
            throw new IllegalArgumentException("Đơn hàng không được null");
        }
    }
}
