package com.swa.order_application_service.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CreateOrderCommand {
    @NotNull(message = "ID của nhà hàng không được để trống")
    private UUID restaurantId;

    @NotNull(message = "ID của khách hàng không được để trống")
    private UUID customerId;
    @NotBlank(message = "Địa chỉ giao hàng không được để trống")
    @Size(min = 5, max = 255, message = "Địa chỉ giao hàng phải có từ 5 đến 255 ký tự")
    private String streetAddress;

    @NotEmpty(message = "Danh sách sản phẩm không được để trống")
    @Size(min = 1, max = 50, message = "Đơn hàng phải có ít nhất 1 và tối đa 50 sản phẩm")
    private List<@Valid OrderItemDto> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemDto {
        @NotNull(message = "ID sản phẩm không được để trống")
        private UUID productId;

        @Min(value = 1, message = "Số lượng sản phẩm phải ít nhất là 1")
        @Max(value = 1000, message = "Số lượng sản phẩm tối đa là 1000")
        private int quantity;

        @NotNull(message = "Giá sản phẩm không được để trống")
        @DecimalMin(value = "0.01", message = "Giá sản phẩm phải lớn hơn 0")
        @Digits(integer = 10, fraction = 2, message = "Giá sản phẩm không hợp lệ (tối đa 10 số nguyên và 2 số thập phân)")
        private BigDecimal price;
    }
}

