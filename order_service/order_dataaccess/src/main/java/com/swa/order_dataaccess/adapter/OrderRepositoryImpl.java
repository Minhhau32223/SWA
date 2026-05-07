package com.swa.order_dataaccess.adapter;

import com.swa.order_application_service.ports.output.repository.OrderRepository;
import com.swa.order_dataaccess.mapper.OrderDataAccessMapper;
import com.swa.order_dataaccess.repository.OrderJpaRepository;
import com.swa.order_domain_core.entity.Order;
import com.swa.order_domain_core.value_object.OrderId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;
    private final OrderDataAccessMapper orderDataAccessMapper;

    @Override
    public Order save(Order order) {
        var entity = orderDataAccessMapper.orderToOrderEntity(order);
        var saved = orderJpaRepository.save(entity);
        return orderDataAccessMapper.orderEntityToOrder(saved);
    }

    @Override
    public Optional<Order> findById(OrderId orderId) {
        return orderJpaRepository.findByIdWithItems(orderId.getValue())
                .map(orderDataAccessMapper::orderEntityToOrder);
    }

    @Override
    public Optional<Order> findByTrackingId(UUID trackingId) {
        return orderJpaRepository.findByTrackingId(trackingId)
                .map(orderDataAccessMapper::orderEntityToOrder);
    }

    @Override
    public List<Order> findByCustomerId(UUID customerId) {
        return orderJpaRepository.findByCustomerIdWithItems(customerId)
                .stream()
                .map(orderDataAccessMapper::orderEntityToOrder)
                .toList();
    }

    @Override
    public List<Order> findAll() {
        return orderJpaRepository.findAllWithItems()
                .stream()
                .map(orderDataAccessMapper::orderEntityToOrder)
                .toList();
    }
}

