package com.swa.order_application_service.handler;

import com.swa.order_application_service.dto.request.CreateOrderCommand;
import com.swa.order_application_service.dto.request.OrderCreatedEvent;
import com.swa.order_application_service.dto.response.CreateOrderResponse;
import com.swa.order_application_service.dto.response.OrderDto;
import com.swa.order_application_service.dto.response.OrderStatisticsDto;
import com.swa.order_application_service.mapper.OrderDtoMapper;
import com.swa.order_application_service.ports.input.service.OrderApplicationService;
import com.swa.order_application_service.ports.output.pubisher.OrderEventPublisher;
import com.swa.order_application_service.ports.output.repository.OrderRepository;
import com.swa.order_application_service.ports.output.repository.VoucherRepository;
import com.swa.order_domain_core.entity.Order;
import com.swa.order_domain_core.entity.OrderItem;
import com.swa.order_domain_core.entity.Voucher;
import com.swa.order_domain_core.exception.OrderDomainException;
import com.swa.order_domain_core.value_object.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderCommandHandler implements OrderApplicationService {

    private final OrderRepository orderRepository;
    private final VoucherRepository voucherRepository;
    private final OrderDtoMapper orderDtoMapper;

    @Override
    @Transactional
    @CacheEvict(value = {"orderHistory", "orderStatistics"}, allEntries = true)
    public CreateOrderResponse createOrder(CreateOrderCommand command) {
        List<OrderItem> items = command.getItems().stream()
                .map(i -> OrderItem.builder()
                        .productId(i.getProductId())
                        .quantity(i.getQuantity())
                        .price(new Money(i.getPrice()))
                        .build())
                .collect(Collectors.toList());

        Money totalPrice = items.stream()
                .map(OrderItem::getSubTotal)
                .reduce(Money.ZERO, Money::add);

        Order order = Order.builder()
                .customerId(new CustomerId(command.getCustomerId()))
                .restaurantId(new RestaurantId(command.getRestaurantId()))
                .streetAddress(command.getStreetAddress())
                .items(items)
                .price(totalPrice)
                .discountAmount(Money.ZERO)
                .build();

        try {
            order.initializeOrder();
            order.validateOrder();
            Order saved = orderRepository.save(order);

            return new CreateOrderResponse(saved.getTrackingId().getValue());
        } catch (OrderDomainException e) {
            order.cancel(e.getMessage());
            orderRepository.save(order);
            throw e;
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = {"orderHistory", "orderStatistics"}, allEntries = true)
    public void updateOrder(UUID orderId, List<CreateOrderCommand.OrderItemDto> items) {
        Order order = orderRepository.findById(new OrderId(orderId))
                .orElseThrow(() -> new OrderDomainException("Không tìm thấy đơn hàng"));

        try {
            if (order.getOrderStatus() != OrderStatus.PENDING) {
                throw new OrderDomainException("Chỉ có thể cập nhật đơn hàng đang chờ xử lý");
            }

            List<OrderItem> newItems = items.stream()
                    .map(i -> OrderItem.builder()
                            .productId(i.getProductId())
                            .quantity(i.getQuantity())
                            .price(new Money(i.getPrice()))
                            .build())
                    .toList();

            order.getItems().clear();
            order.getItems().addAll(newItems);

            order.recalculatePrice();
            order.validateOrder();

            orderRepository.save(order);
        } catch (OrderDomainException e) {
            order.cancel(e.getMessage());
            orderRepository.save(order);
            throw e;
        }
    }

    @Override
    @Cacheable(value = "orderHistory", key = "#id")
    public List<OrderDto> getOrdersByCustomer(UUID id) {
        List<Order> orders = orderRepository.findByCustomerId(id);
        return orders.stream()
                .map(orderDtoMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "orderStatistics")
    public OrderStatisticsDto getStatistics() {
//        lấy những đơn duyệt rồi đem thống kê
//        List<Order> orders = orderRepository.findAll().stream()
//                .filter(o -> o.getOrderStatus() == OrderStatus.APPROVED)
//                .toList();
        List<Order> orders = orderRepository.findAll();
        long totalOrders = orders.size();
        var totalRevenue = orders.stream()
                .map(o -> o.getPrice().getAmount())
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

        var avg = totalOrders > 0
                ? totalRevenue.divide(java.math.BigDecimal.valueOf(totalOrders), java.math.RoundingMode.HALF_UP)
                : java.math.BigDecimal.ZERO;

        return new OrderStatisticsDto(totalOrders, totalRevenue, avg);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"orderHistory", "orderStatistics"}, allEntries = true)
    public void applyVoucher(UUID orderId, String code) {
        Order order = orderRepository.findById(new OrderId(orderId))
                .orElseThrow(() -> new OrderDomainException("Không tìm thấy đơn hàng"));
//           if (order.getOrderStatus() != OrderStatus.PENDING) {
//                throw new OrderDomainException("Chỉ có thể áp dụng voucher cho đơn hàng đang chờ xử lý");
//            }
        Voucher voucher = voucherRepository.findVoucherByCode(code)
                .orElseThrow(() -> new OrderDomainException("Không tìm thấy mã giảm giá"));

        if (!voucher.isValidNow()) {
            throw new OrderDomainException("Mã giảm giá đã hết hạn hoặc chưa có hiệu lực");
        }

        order.applyVoucher(voucher);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"orderHistory", "orderStatistics"}, allEntries = true)
    public void rateOrder(UUID orderId, int rating) {
        Order order = orderRepository.findById(new OrderId(orderId))
                .orElseThrow(() -> new OrderDomainException("Không tìm thấy đơn hàng"));

        try {
            if (order.getOrderStatus() != OrderStatus.APPROVED) {
                throw new OrderDomainException("Chỉ có thể đánh giá đơn hàng đã được xác nhận");
            }

            if (rating < 1 || rating > 5) {
                throw new OrderDomainException("Đánh giá phải từ 1 đến 5 sao");
            }

            order.rate((byte) rating);
            orderRepository.save(order);
        } catch (OrderDomainException e) {
            order.cancel(e.getMessage());
            orderRepository.save(order);
            throw e;
        }
    }

    @Override
    @CacheEvict(value = {"orderHistory", "orderStatistics"}, allEntries = true)
    public void approveOrder(UUID orderId) {
        Order order = orderRepository.findById(new OrderId(orderId))
                .orElseThrow(() -> new OrderDomainException("Không tìm thấy đơn hàng"));

        try {
            if (order.getOrderStatus() != OrderStatus.PENDING) {
                throw new OrderDomainException("Chỉ có thể xác nhận đơn hàng đang chờ xử lý");
            }

            order.approve();
            orderRepository.save(order);
        } catch (OrderDomainException e) {
            order.cancel(e.getMessage());
            orderRepository.save(order);
            throw e;
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = {"orderHistory", "orderStatistics"}, allEntries = true)
    public void payOrder(UUID orderId) {
        Order order = orderRepository.findById(new OrderId(orderId))
                .orElseThrow(() -> new OrderDomainException("Không tìm thấy đơn hàng"));

        try {
            order.pay();
            orderRepository.save(order);
        } catch (OrderDomainException e) {
            // Already handled internally or just re-throw
            throw e;
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = {"orderHistory", "orderStatistics"}, allEntries = true)
    public void cancelOrder(UUID orderId, String reason) {
        Order order = orderRepository.findById(new OrderId(orderId))
                .orElseThrow(() -> new OrderDomainException("Không tìm thấy đơn hàng"));
        
        order.cancel(reason);
        orderRepository.save(order);
    }
}