package com.swa.order_application_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 3L;

    private UUID id;
    private UUID customerId;
    private UUID restaurantId;
    private UUID trackingId;
    private BigDecimal totalPrice;
    private BigDecimal discountAmount;
    private String orderStatus;
    private Byte rating;
    private UUID voucherId;
    private String streetAddress;
    private List<OrderItemDto> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemDto {
        private BigDecimal price;
        private int quantity;
        private UUID productId;
    }
}
