package com.swa.order_messaging.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class NotificationService {

    @Async("asyncExecutor")
    public void sendOrderApprovedNotification(UUID customerId) {
        System.out.println("📩 Sending notification to customer " + customerId);
    }

    @Async("asyncExecutor")
    public void sendRatingThankYou(UUID customerId, int rating) {
        System.out.println("⭐ Thank you message for rating " + rating + " stars");
    }
}