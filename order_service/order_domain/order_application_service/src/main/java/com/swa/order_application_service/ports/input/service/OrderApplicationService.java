package com.swa.order_application_service.ports.input.service;

import com.swa.order_application_service.dto.request.CreateOrderCommand;
import com.swa.order_application_service.dto.response.CreateOrderResponse;
import com.swa.order_application_service.dto.response.OrderDto;
import com.swa.order_application_service.dto.response.OrderStatisticsDto;

import java.util.List;
import java.util.UUID;

public interface OrderApplicationService {
    CreateOrderResponse createOrder(CreateOrderCommand command);
    void updateOrder(UUID orderId, List<CreateOrderCommand.OrderItemDto> items);

    List<OrderDto> getOrdersByCustomer(UUID id);

    OrderStatisticsDto getStatistics();

    void applyVoucher(UUID orderId, String voucherCode);

    void rateOrder(UUID orderId, int rating);

    void approveOrder(UUID orderId);
    void payOrder(UUID orderId);
    void cancelOrder(UUID orderId, String reason);
}

