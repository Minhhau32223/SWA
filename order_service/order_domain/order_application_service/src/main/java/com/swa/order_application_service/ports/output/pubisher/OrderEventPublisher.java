package com.swa.order_application_service.ports.output.pubisher;

import com.swa.order_application_service.dto.request.OrderCreatedEvent;

public interface OrderEventPublisher {
    void publish(OrderCreatedEvent event);
}
