package com.swa.order_domain_core.entity;

import com.swa.order_domain_core.exception.OrderDomainException;
import com.swa.order_domain_core.value_object.*;
import lombok.*;

import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder(toBuilder = true)
public class Order extends AggregateRoot<OrderId> {

    private CustomerId customerId;
    private RestaurantId restaurantId;
    private TrackingId trackingId;
    private Money price;
    private Money discountAmount;
    private List<OrderItem> items = new java.util.ArrayList<>();
    private OrderStatus orderStatus;
    private VoucherId voucherId;
    private Byte rating;
    private String streetAddress;
    private String failureMessage;

    public void initializeOrder() {
        setId(OrderId.generate());
        this.trackingId = TrackingId.generate();
        this.orderStatus = OrderStatus.PENDING;
        this.discountAmount = Money.ZERO;
    }

    public void recalculatePrice() {
        this.price = items.stream()
                .map(OrderItem::getSubTotal)
                .reduce(Money.ZERO, Money::add);
        this.discountAmount = Money.ZERO;
    }

    public void validateOrder() {
        if (price == null || !price.isGreaterThanZero()) {
            throw new OrderDomainException("Tổng giá trị đơn hàng phải lớn hơn 0.");
        }
        if (items == null || items.isEmpty()) {
            throw new OrderDomainException("Đơn hàng phải chứa ít nhất một sản phẩm.");
        }
        validateItemsPrice();
    }

    private void validateItemsPrice() {
        Money orderItemsTotal = items.stream()
                .map(orderItem -> {
                    validateItemPrice(orderItem);
                    return orderItem.getSubTotal();
                })
                .reduce(Money.ZERO, Money::add);

        if (!price.equals(orderItemsTotal)) {
            throw new OrderDomainException(
                    "Tổng tiền: " + price.getAmount() +
                            " không khớp với chi tiết đơn hàng : " +
                            orderItemsTotal.getAmount() + "!");
        }
    }

    private void validateItemPrice(OrderItem orderItem) {
        if (orderItem.getSubTotal() == null || !orderItem.getSubTotal().isGreaterThanZero()) {
            throw new OrderDomainException("Giá trị của item không hợp lệ.");
        }
    }

    public void pay() {
        if (orderStatus != OrderStatus.PENDING) {
            throw new OrderDomainException("Đơn hàng không ở trạng thái phù hợp để thanh toán!");
        }
        this.orderStatus = OrderStatus.PAID;
    }

    public void applyVoucher(Voucher voucher) {
        if (!voucher.isValidNow()) {
            throw new OrderDomainException("Mã giảm giá không hợp lệ");
        }
        this.discountAmount = voucher.calculateDiscount(this.price);
        this.price = this.price.subtract(discountAmount);
        this.voucherId = voucher.getId();
    }

    public void rate(byte rating) {
        if (rating < 1 || rating > 5) {
            throw new OrderDomainException("Đánh giá phải từ 1 đến 5 sao");
        }
        if (this.orderStatus != OrderStatus.APPROVED) {
            throw new OrderDomainException("Chỉ có thể đánh giá đơn hàng đã được xác nhận");
        }
        this.rating = rating;
    }

    public void approve() {
        if (this.orderStatus != OrderStatus.PENDING) {
            throw new OrderDomainException("Chỉ có thể xác nhận đơn hàng đang chờ xử lý");
        }
        this.orderStatus = OrderStatus.APPROVED;
    }

    public void cancel(String reason) {
        this.orderStatus = OrderStatus.CANCELLED;
        this.failureMessage = reason;
    }
}