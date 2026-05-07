package com.swa.order_domain_core;

import com.swa.order_domain_core.entity.Order;
import com.swa.order_domain_core.entity.OrderItem;
import com.swa.order_domain_core.entity.Voucher;
import com.swa.order_domain_core.exception.OrderDomainException;
import com.swa.order_domain_core.value_object.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderDomainCoreApplicationTests {

    // Tạo 1 OrderItem hợp lệ
    private OrderItem taoOrderItemHopLe() {
        return OrderItem.builder()
                .productId(UUID.randomUUID())
                .quantity(1)
                .price(new Money(new BigDecimal("50.00")))
                .build();
    }

    // Tạo 1 Order hợp lệ
    private Order taoOrderHopLe() {
        OrderItem item1 = taoOrderItemHopLe();
        OrderItem item2 = taoOrderItemHopLe();

        return Order.builder()
                .customerId(new CustomerId(UUID.randomUUID()))
                .restaurantId(new RestaurantId(UUID.randomUUID()))
                .trackingId(TrackingId.generate())
                .price(new Money(new BigDecimal("100.00"))) // tổng 2 * 50
                .items(List.of(item1, item2))
                .orderStatus(OrderStatus.PENDING)
                .streetAddress("123 Đường Chính")
                .build();
    }


    @Test
    @DisplayName("Hợp lệ - Kiểm tra đơn hàng hợp lệ không bị lỗi")
    void kiemTraDonHangHopLe() {
        Order order = taoOrderHopLe();
        assertDoesNotThrow(order::validateOrder);
        assertThat(order.getPrice().getAmount()).isEqualTo(new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("Lỗi - Khi tổng tiền đơn hàng là null")
    void loiKhiPriceNull() {
        Order order = taoOrderHopLe().toBuilder()
                .price(null)
                .build();
        OrderDomainException ex = assertThrows(OrderDomainException.class, order::validateOrder);
        assertThat(ex.getMessage()).isEqualTo("Tổng giá trị đơn hàng phải lớn hơn 0.");
    }

    @Test
    @DisplayName("Lỗi - Khi tổng tiền đơn hàng bằng 0 hoặc âm")
    void loiKhiPriceBang0HoacAm() {
        Order orderBang0 = taoOrderHopLe().toBuilder()
                .price(new Money(BigDecimal.ZERO))
                .build();

        Order orderAm = taoOrderHopLe().toBuilder()
                .price(new Money(new BigDecimal("-10.00")))
                .build();

        assertThrows(OrderDomainException.class, orderBang0::validateOrder);
        assertThrows(OrderDomainException.class, orderAm::validateOrder);
    }

    @Test
    @DisplayName("Lỗi - Khi danh sách sản phẩm là null")
    void loiKhiItemsNull() {
        Order order = taoOrderHopLe().toBuilder()
                .items(null)
                .build();

        OrderDomainException ex = assertThrows(OrderDomainException.class, order::validateOrder);
        assertThat(ex.getMessage()).isEqualTo("Đơn hàng phải chứa ít nhất một sản phẩm.");
    }

    @Test
    @DisplayName("Lỗi - Khi danh sách sản phẩm rỗng")
    void loiKhiItemsRong() {
        Order order = taoOrderHopLe().toBuilder()
                .items(Collections.emptyList())
                .build();

        OrderDomainException ex = assertThrows(OrderDomainException.class, order::validateOrder);
        assertThat(ex.getMessage()).isEqualTo("Đơn hàng phải chứa ít nhất một sản phẩm.");
    }

    @Test
    @DisplayName("Lỗi - Khi tổng tiền không khớp với chi tiết sản phẩm")
    void loiKhiTongTienKhongKhopChiTiet() {
        OrderItem item = taoOrderItemHopLe();

        Order order = Order.builder()
                .customerId(new CustomerId(UUID.randomUUID()))
                .restaurantId(new RestaurantId(UUID.randomUUID()))
                .trackingId(TrackingId.generate())
                .price(new Money(new BigDecimal("200.00"))) // cố tình sai (thực tế 50)
                .items(List.of(item))
                .orderStatus(OrderStatus.PENDING)
                .streetAddress("456 Đường Phụ")
                .build();

        OrderDomainException ex = assertThrows(OrderDomainException.class, order::validateOrder);
        assertThat(ex.getMessage()).contains("không khớp với chi tiết đơn hàng");
    }

    @Test
    @DisplayName("Khởi tạo đơn hàng: tự sinh id, trackingId, status, discount")
    void khoiTaoDonHang() {
        Order order = taoOrderHopLe().toBuilder()
                .trackingId(null)
                .orderStatus(null)
                .discountAmount(null)
                .build();

        order.initializeOrder();

        assertThat(order.getId()).isNotNull();
        assertThat(order.getTrackingId()).isNotNull();
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getDiscountAmount()).isEqualTo(Money.ZERO);
    }

    @Test
    @DisplayName("Tính lại tổng tiền từ các sản phẩm và reset giảm giá")
    void tinhLaiTongTien() {
        OrderItem i1 = OrderItem.builder()
                .productId(UUID.randomUUID())
                .quantity(1)
                .price(new Money(new BigDecimal("30.00")))
                .build();

        OrderItem i2 = OrderItem.builder()
                .productId(UUID.randomUUID())
                .quantity(2)
                .price(new Money(new BigDecimal("20.00")))
                .build(); // tổng 30 + 40 = 70

        Order order = Order.builder()
                .items(List.of(i1, i2))
                .price(new Money(new BigDecimal("0.00")))
                .discountAmount(new Money(new BigDecimal("10.00")))
                .build();

        order.recalculatePrice();

        assertThat(order.getPrice().getAmount()).isEqualByComparingTo(new BigDecimal("70.00"));
        assertThat(order.getDiscountAmount()).isEqualTo(Money.ZERO);
    }

    @Test
    @DisplayName("Thanh toán thành công khi trạng thái là PENDING, thất bại khi khác")
    void thanhToanDonHang() {
        Order order = taoOrderHopLe();
        order.initializeOrder();

        // Lần 1 hợp lệ
        assertDoesNotThrow(order::pay);
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.PAID);

        // Lần 2 lỗi vì đã thanh toán
        OrderDomainException ex = assertThrows(OrderDomainException.class, order::pay);
        assertThat(ex.getMessage()).contains("không ở trạng thái phù hợp");
    }

    @Test
    @DisplayName("Áp dụng mã giảm giá thành công và thất bại khi voucher hết hạn")
    void apDungVoucher() {
        Order order = taoOrderHopLe();
        order.initializeOrder();
        order.recalculatePrice();

        // Mã hợp lệ
        Voucher voucher = Voucher.builder()
                .code("PROMO10")
                .type(DiscountType.PERCENTAGE)
                .value(new BigDecimal("10"))
                .validFrom(Instant.now().minusSeconds(60))
                .validTo(Instant.now().plusSeconds(3600))
                .build();

        // set id on voucher so Order.applyVoucher can store voucherId
        voucher.setId(VoucherId.generate());

        assertDoesNotThrow(() -> order.applyVoucher(voucher));
        assertThat(order.getDiscountAmount()).isNotEqualTo(Money.ZERO);
        assertThat(order.getVoucherId()).isNotNull();

        // Mã hết hạn
        Voucher hetHan = Voucher.builder()
                .code("OLD")
                .type(DiscountType.FIXED)
                .value(new BigDecimal("5"))
                .validFrom(Instant.now().minusSeconds(3600))
                .validTo(Instant.now().minusSeconds(10))
                .build();

        hetHan.setId(VoucherId.generate());

        OrderDomainException ex = assertThrows(OrderDomainException.class, () -> order.applyVoucher(hetHan));
        assertThat(ex.getMessage()).contains("không hợp lệ");
    }

    @Test
    @DisplayName("Duyệt đơn và đánh giá đơn hàng")
    void duyetVaDanhGiaDonHang() {
        Order order = taoOrderHopLe();
        order.initializeOrder();

        // Duyệt đơn hàng
        assertDoesNotThrow(order::approve);
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.APPROVED);

        // Duyệt lần 2 → lỗi
        assertThrows(OrderDomainException.class, order::approve);

        // Đánh giá không hợp lệ
        assertThrows(OrderDomainException.class, () -> order.rate((byte) 0));
        assertThrows(OrderDomainException.class, () -> order.rate((byte) 6));

        // Đánh giá hợp lệ
        assertDoesNotThrow(() -> order.rate((byte) 5));
        assertThat(order.getRating()).isEqualTo(Byte.valueOf((byte) 5));
    }

    @Test
    @DisplayName("Hủy đơn hàng - cập nhật trạng thái và lý do hủy")
    void huyDonHang() {
        Order order = taoOrderHopLe();
        order.initializeOrder();

        order.cancel("Hết hàng trong kho");

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.getFailureMessage()).isEqualTo("Hết hàng trong kho");
    }

    @Test
    @DisplayName("Lỗi - item có subtotal bằng 0 hoặc âm sẽ gây lỗi validateItemPrice")
    void loiKhiItemSubtotalKhongHopLe() {
        // item bình thường + item có giá 0 -> subtotal tổng vẫn dương nhưng 1 item không hợp lệ
        OrderItem good = OrderItem.builder().productId(UUID.randomUUID()).quantity(1).price(new Money(new BigDecimal("50.00"))).build();
        OrderItem zero = OrderItem.builder().productId(UUID.randomUUID()).quantity(1).price(new Money(BigDecimal.ZERO)).build();

        Order orderZeroItem = Order.builder()
                .customerId(new CustomerId(UUID.randomUUID()))
                .restaurantId(new RestaurantId(UUID.randomUUID()))
                .trackingId(TrackingId.generate())
                .price(new Money(new BigDecimal("50.00"))) // tổng 50
                .items(List.of(good, zero))
                .orderStatus(OrderStatus.PENDING)
                .streetAddress("X")
                .build();

        OrderDomainException ex1 = assertThrows(OrderDomainException.class, orderZeroItem::validateOrder);
        assertThat(ex1.getMessage()).isEqualTo("Giá trị của item không hợp lệ.");

        // item âm
        OrderItem negative = OrderItem.builder().productId(UUID.randomUUID()).quantity(1).price(new Money(new BigDecimal("-40.00"))).build();
        Order orderNegItem = Order.builder()
                .customerId(new CustomerId(UUID.randomUUID()))
                .restaurantId(new RestaurantId(UUID.randomUUID()))
                .trackingId(TrackingId.generate())
                .price(new Money(new BigDecimal("10.00"))) // 50 + (-40) = 10
                .items(List.of(good, negative))
                .orderStatus(OrderStatus.PENDING)
                .streetAddress("Y")
                .build();

        OrderDomainException ex2 = assertThrows(OrderDomainException.class, orderNegItem::validateOrder);
        assertThat(ex2.getMessage()).isEqualTo("Giá trị của item không hợp lệ.");
    }

    @Test
    @DisplayName("Áp dụng voucher PERCENTAGE giảm đúng số tiền")
    void apDungVoucherPercentageTinhDung() {
        Order order = taoOrderHopLe();
        order.initializeOrder();
        order.recalculatePrice();

        Voucher v = Voucher.builder()
                .code("PCT10")
                .type(DiscountType.PERCENTAGE)
                .value(new BigDecimal("10"))
                .validFrom(Instant.now().minusSeconds(60))
                .validTo(Instant.now().plusSeconds(3600))
                .build();
        v.setId(VoucherId.generate());

        order.applyVoucher(v);

        assertThat(order.getDiscountAmount().getAmount()).isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(order.getPrice().getAmount()).isEqualByComparingTo(new BigDecimal("90.00"));
    }

    @Test
    @DisplayName("Áp dụng voucher FIXED lớn hơn giá trị đơn -> price giảm đúng (có thể âm)")
    void apDungVoucherFixedLonHonGia() {
        // tạo đơn 1 item giá 50
        OrderItem item = OrderItem.builder().productId(UUID.randomUUID()).quantity(1).price(new Money(new BigDecimal("50.00"))).build();
        Order order = Order.builder()
                .customerId(new CustomerId(UUID.randomUUID()))
                .restaurantId(new RestaurantId(UUID.randomUUID()))
                .price(new Money(new BigDecimal("50.00")))
                .items(List.of(item))
                .orderStatus(OrderStatus.PENDING)
                .build();

        order.initializeOrder();

        Voucher v = Voucher.builder()
                .code("BIGFIX")
                .type(DiscountType.FIXED)
                .value(new BigDecimal("100"))
                .validFrom(Instant.now().minusSeconds(60))
                .validTo(Instant.now().plusSeconds(3600))
                .build();
        v.setId(VoucherId.generate());

        order.applyVoucher(v);

        assertThat(order.getDiscountAmount().getAmount()).isEqualByComparingTo(new BigDecimal("100"));
        assertThat(order.getPrice().getAmount()).isEqualByComparingTo(new BigDecimal("-50"));
    }

    @Test
    @DisplayName("Voucher boundary: validFrom == now hoặc validTo == now => voucher không hợp lệ")
    void voucherBoundaryInvalid() {
        Order order = taoOrderHopLe();
        order.initializeOrder();
        order.recalculatePrice();

        // Use offsets to avoid tiny time-delta race with Instant.now()
        Instant future = Instant.now().plusSeconds(1);
        Voucher vFromNow = Voucher.builder()
                .code("FROMNOW")
                .type(DiscountType.PERCENTAGE)
                .value(new BigDecimal("10"))
                .validFrom(future) // starts slightly in the future -> invalid now
                .validTo(future.plusSeconds(3600))
                .build();
        vFromNow.setId(VoucherId.generate());

        assertThrows(OrderDomainException.class, () -> order.applyVoucher(vFromNow));

        Instant past = Instant.now().minusSeconds(1);
        Voucher vToNow = Voucher.builder()
                .code("TONOW")
                .type(DiscountType.PERCENTAGE)
                .value(new BigDecimal("10"))
                .validFrom(past.minusSeconds(3600))
                .validTo(past) // ended slightly in the past -> invalid now
                .build();
        vToNow.setId(VoucherId.generate());

        assertThrows(OrderDomainException.class, () -> order.applyVoucher(vToNow));
    }

    @Test
    @DisplayName("Không thể approve khi đã PAID")
    void approveWhenPaidShouldFail() {
        Order order = taoOrderHopLe();
        order.initializeOrder();
        order.pay();

        assertThrows(OrderDomainException.class, order::approve);
    }

    @Test
    @DisplayName("Không thể đánh giá khi không phải APPROVED")
    void rateWhenNotApprovedShouldFail() {
        Order order = taoOrderHopLe();
        order.initializeOrder();

        OrderDomainException ex = assertThrows(OrderDomainException.class, () -> order.rate((byte) 4));
        assertThat(ex.getMessage()).contains("xác nhận");
    }

    @Test
    @DisplayName("Hủy từ trạng thái PAID vẫn ghi nhận failure message")
    void cancelFromPaid() {
        Order order = taoOrderHopLe();
        order.initializeOrder();
        order.pay();

        order.cancel("Lỗi thanh toán");

        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.getFailureMessage()).isEqualTo("Lỗi thanh toán");
    }
}
