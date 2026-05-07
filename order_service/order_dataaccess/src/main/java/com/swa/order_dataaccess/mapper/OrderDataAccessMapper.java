package com.swa.order_dataaccess.mapper;

import com.swa.order_dataaccess.entity.OrderEntity;
import com.swa.order_dataaccess.entity.OrderItemEntity;
import com.swa.order_domain_core.entity.Order;
import com.swa.order_domain_core.entity.OrderItem;
import com.swa.order_domain_core.value_object.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderDataAccessMapper {

    public OrderEntity orderToOrderEntity(Order order) {
        if (order == null) return null;

        OrderEntity orderEntity = OrderEntity.builder()
                .id(order.getId() != null ? order.getId().getValue() : null)
                .trackingId(order.getTrackingId() != null ? order.getTrackingId().getValue() : null)
                .customerId(order.getCustomerId() != null ? order.getCustomerId().getValue() : null)
                .restaurantId(order.getRestaurantId() != null ? order.getRestaurantId().getValue() : null)
                .totalPrice(order.getPrice() != null ? order.getPrice().getAmount() : null)
                .discountAmount(order.getDiscountAmount() != null ? order.getDiscountAmount().getAmount() : null)
                .streetAddress(order.getStreetAddress())
                .orderStatus(order.getOrderStatus())
                .voucherId(order.getVoucherId() != null ? order.getVoucherId().getValue() : null)
                .failureMessage(order.getFailureMessage() != null ? order.getFailureMessage() : null)
                .rating(order.getRating())
                .build();

        if (order.getItems() != null) {
            List<OrderItemEntity> itemEntities = order.getItems().stream()
                    .map(i -> {
                        OrderItemEntity itemEntity = OrderItemEntity.builder()
                                .productId(i.getProductId())
                                .price(i.getPrice().getAmount())
                                .quantity(i.getQuantity())
                                .build();
                        itemEntity.setOrder(orderEntity);
                        return itemEntity;
                    })
                    .collect(Collectors.toList());
            orderEntity.setItems(itemEntities);
        }

        return orderEntity;
    }

    public Order orderEntityToOrder(OrderEntity entity) {
        if (entity == null) return null;

        Order.OrderBuilder builder = Order.builder()
                .customerId(entity.getCustomerId() != null ? new CustomerId(entity.getCustomerId()) : null)
                .restaurantId(entity.getRestaurantId() != null ? new RestaurantId(entity.getRestaurantId()) : null)
                .trackingId(entity.getTrackingId() != null ? new TrackingId(entity.getTrackingId()) : null)
                .price(entity.getTotalPrice() != null ? new Money(entity.getTotalPrice()) : null)
                .discountAmount(entity.getDiscountAmount() != null ? new Money(entity.getDiscountAmount()) : Money.ZERO)
                .streetAddress(entity.getStreetAddress())
                .orderStatus(entity.getOrderStatus())
                .voucherId(entity.getVoucherId() != null ? new VoucherId(entity.getVoucherId()) : null)
                .failureMessage(entity.getFailureMessage() != null ? entity.getFailureMessage() : null)
                .rating(entity.getRating());

        if (entity.getItems() != null) {
            List<OrderItem> items = entity.getItems().stream()
                    .map(i -> OrderItem.builder()
                            .productId(i.getProductId())
                            .price(new Money(i.getPrice()))
                            .quantity(i.getQuantity())
                            .build())
                    .collect(Collectors.toList());
            builder.items(items);
        }

        Order order = builder.build();

        if (entity.getId() != null) {
            order.setId(new OrderId(entity.getId()));
        }

        return order;
    }
}
