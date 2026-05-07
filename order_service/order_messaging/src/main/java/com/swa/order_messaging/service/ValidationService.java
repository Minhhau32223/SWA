package com.swa.order_messaging.service;

import com.swa.order_application_service.dto.request.OrderCreatedEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ValidationService {

    @Async("asyncExecutor")
    public void validateOrder(OrderCreatedEvent event) {
        System.out.println(event.order().getId());
    }
}
