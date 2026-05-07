package com.swa.order_application_service.mapper;

import com.swa.order_application_service.dto.response.OrderDto;
import com.swa.order_domain_core.entity.Order;
import com.swa.order_domain_core.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class OrderDtoMapper {

    public OrderDto toDto(Order order) {
        return OrderDto.builder()
                .id(order.getId() != null ? order.getId().getValue() : null)
                .customerId(order.getCustomerId() != null ? order.getCustomerId().getValue() : null)
                .restaurantId(order.getRestaurantId() != null ? order.getRestaurantId().getValue() : null)
                .trackingId(order.getTrackingId() != null ? order.getTrackingId().getValue() : null)
                .totalPrice(order.getPrice() != null ? order.getPrice().getAmount() : null)
                .discountAmount(order.getDiscountAmount() != null ? order.getDiscountAmount().getAmount() : null)
                .orderStatus(order.getOrderStatus() != null ? order.getOrderStatus().name() : null)
                .rating(order.getRating())
                .voucherId(order.getVoucherId() != null ? order.getVoucherId().getValue() : null)
                .streetAddress(order.getStreetAddress())
                .items(order.getItems() != null
                        ? order.getItems().stream().map(this::toItemDto).collect(Collectors.toList())
                        : null)
                .build();
    }

    private OrderDto.OrderItemDto toItemDto(OrderItem item) {
        return OrderDto.OrderItemDto.builder()
                .price(item.getPrice().getAmount())
                .quantity(item.getQuantity())
                .productId(item.getProductId())
                .build();
    }
}
