package com.swa.order_application_service.ports.output.repository;

import com.swa.order_domain_core.entity.Order;
import com.swa.order_domain_core.entity.Voucher;
import com.swa.order_domain_core.value_object.OrderId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(OrderId id);
    Optional<Order> findByTrackingId(UUID trackingId);
    List<Order> findByCustomerId(UUID customerId);
    List<Order> findAll();
}