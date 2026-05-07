package com.swa.order_container;

import com.swa.order_application_service.dto.request.CreateOrderCommand;
import com.swa.order_application_service.dto.response.CreateOrderResponse;
import com.swa.order_application_service.ports.input.service.OrderApplicationService;
import com.swa.order_application_service.ports.output.repository.OrderRepository;
import com.swa.order_domain_core.entity.Order;
import com.swa.order_domain_core.value_object.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class OrderApplicationServiceIntegrationTest {

    @Autowired
    private OrderApplicationService orderApplicationService;

    @Autowired
    private OrderRepository orderRepository;

    private UUID restaurantId;
    private UUID customerId;

    @BeforeEach
    void setup() {
        restaurantId = UUID.randomUUID();
        customerId = UUID.fromString("191c5c10-acf0-11f0-a612-0242ac120004");
    }

    @Test
    void createOrder_shouldPersistAndReturnResponse() {
        UUID productId = UUID.randomUUID();
        CreateOrderCommand.OrderItemDto item = new CreateOrderCommand.OrderItemDto(
                productId, 2, new BigDecimal("50000")
        );

        CreateOrderCommand command = CreateOrderCommand.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .streetAddress("123 Test Street")
                .items(List.of(item))
                .build();

        CreateOrderResponse response = orderApplicationService.createOrder(command);

        assertThat(response).isNotNull();
        assertThat(response.getOrderTrackingId()).isNotNull();

        Order saved = orderRepository.findByTrackingId(response.getOrderTrackingId()).orElseThrow();
        assertThat(saved.getPrice()).isNotNull();
        assertThat(saved.getOrderStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(saved.getItems()).hasSize(1);
    }

    @Test
    void approveOrder_shouldChangeStatusToApproved() {
        UUID productId = UUID.randomUUID();
        CreateOrderCommand.OrderItemDto item = new CreateOrderCommand.OrderItemDto(
                productId, 1, new BigDecimal("10000")
        );

        CreateOrderCommand command = CreateOrderCommand.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .streetAddress("456 Test Blvd")
                .items(List.of(item))
                .build();

        var response = orderApplicationService.createOrder(command);
        Order order = orderRepository.findByTrackingId(response.getOrderTrackingId()).orElseThrow();

        orderApplicationService.approveOrder(order.getId().getValue());

        Order approved = orderRepository.findById(order.getId()).orElseThrow();
        assertThat(approved.getOrderStatus()).isEqualTo(OrderStatus.APPROVED);
    }

    @Test
    void rateOrder_shouldSaveRating() {
        UUID productId = UUID.randomUUID();
        CreateOrderCommand.OrderItemDto item = new CreateOrderCommand.OrderItemDto(
                productId, 1, new BigDecimal("20000")
        );

        CreateOrderCommand command = CreateOrderCommand.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .streetAddress("789 Test Lane")
                .items(List.of(item))
                .build();

        var response = orderApplicationService.createOrder(command);
        Order order = orderRepository.findByTrackingId(response.getOrderTrackingId()).orElseThrow();

        orderApplicationService.approveOrder(order.getId().getValue());
        orderApplicationService.rateOrder(order.getId().getValue(), 5);

        Order rated = orderRepository.findById(order.getId()).orElseThrow();
        assertThat(rated.getRating()).isEqualTo((byte) 5);
    }

    @Test
    void getOrdersByCustomer_shouldReturnList() {
        UUID productId = UUID.randomUUID();
        CreateOrderCommand.OrderItemDto item = new CreateOrderCommand.OrderItemDto(
                productId, 2, new BigDecimal("25000")
        );

        CreateOrderCommand command = CreateOrderCommand.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .streetAddress("Test street")
                .items(List.of(item))
                .build();

        orderApplicationService.createOrder(command);

        var orders = orderApplicationService.getOrdersByCustomer(customerId);
        assertThat(orders).isNotEmpty();
    }

    @Test
    void getStatistics_shouldReturnSummary() {
        var stats = orderApplicationService.getStatistics();
        assertThat(stats).isNotNull();
        assertThat(stats.getTotalOrders()).isGreaterThanOrEqualTo(0);
    }
}
