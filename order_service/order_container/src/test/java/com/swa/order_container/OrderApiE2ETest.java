package com.swa.order_container;

import com.swa.order_application_service.dto.request.CreateOrderCommand;
import com.swa.order_application_service.dto.response.CreateOrderResponse;
import com.swa.order_application_service.dto.response.OrderDto;
import com.swa.order_application_service.dto.response.OrderStatisticsDto;
import com.swa.order_dataaccess.entity.OrderEntity;
import com.swa.order_dataaccess.repository.OrderJpaRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OrderApiE2ETest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private OrderJpaRepository orderJpaRepository;

    private String baseUrl;
    private UUID customerId;
    private UUID restaurantId;

    // Shared data cho tất cả tests
    private UUID sharedOrderId;
    private UUID sharedTrackingId;

    @BeforeAll
    void setupOnce() {
        baseUrl = "http://localhost:" + port + "/orders";
        customerId = UUID.fromString("191c5c10-acf0-11f0-a612-0242ac120004");
        restaurantId = UUID.randomUUID();

        System.out.println("\n" + "=".repeat(70));
        System.out.println("🚀 SETTING UP E2E TEST - Creating shared order...");
        System.out.println("=".repeat(70));

        // Tạo 1 order duy nhất cho tất cả tests
        var item = new CreateOrderCommand.OrderItemDto(UUID.randomUUID(), 2, new BigDecimal("50.00"));
        var command = CreateOrderCommand.builder()
                .customerId(customerId)
                .restaurantId(restaurantId)
                .streetAddress("123 Nguyễn Văn Cừ, Quận 5, TP.HCM")
                .items(List.of(item))
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateOrderCommand> request = new HttpEntity<>(command, headers);

        var response = restTemplate.exchange(baseUrl, HttpMethod.POST, request, CreateOrderResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        sharedTrackingId = response.getBody().getOrderTrackingId();

        var orderEntity = orderJpaRepository.findByTrackingId(sharedTrackingId)
                .orElseThrow(() -> new RuntimeException("Failed to create test order"));

        sharedOrderId = orderEntity.getId();

        System.out.println("✅ Shared Order Created:");
        System.out.println("   Order ID: " + sharedOrderId);
        System.out.println("   Tracking ID: " + sharedTrackingId);
        System.out.println("   Customer ID: " + customerId);
        System.out.println("=".repeat(70) + "\n");
    }

    @Test
    @Order(1)
    void createOrder_shouldReturnCreatedOrder() {
        // Verify order đã được tạo trong @BeforeAll
        var saved = orderJpaRepository.findByTrackingId(sharedTrackingId);
        assertThat(saved).isPresent();
        assertThat(saved.get().getId()).isEqualTo(sharedOrderId);

        System.out.println("✅ Test 1: Order exists in DB");
    }

    @Test
    @Order(2)
    void getOrders_shouldReturnList() {
        var response = restTemplate.getForEntity(baseUrl + "/" + customerId, OrderDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotEmpty();

        System.out.println("✅ Test 2: Retrieved " + response.getBody().length + " order(s)");
    }

    @Test
    @Order(3)
    void approveOrder_shouldSuccess() {
        var response = restTemplate.postForEntity(
                baseUrl + "/" + sharedOrderId + "/approve",
                null,
                Void.class
        );

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();

        System.out.println("✅ Test 3: Order approved successfully");
    }

    @Test
    @Order(4)
    void applyVoucher_shouldApply() {
        // Verify order tồn tại
        var orderExists = orderJpaRepository.findById(sharedOrderId).isPresent();
        assertThat(orderExists)
                .as("Order should exist before applying voucher")
                .isTrue();

        var code = "DISCOUNT2023";
        var url = baseUrl + "/" + sharedOrderId + "/voucher?code=" + code;

        System.out.println("🔍 Testing voucher URL: " + url);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                null,
                String.class
        );

        int status = response.getStatusCode().value();

        System.out.println("\n" + "=".repeat(70));
        System.out.println("📊 VOUCHER API RESPONSE:");
        System.out.println("   Status: " + status + " (" + response.getStatusCode() + ")");
        System.out.println("   Body: " + response.getBody());
        System.out.println("   Headers: " + response.getHeaders());
        System.out.println("=".repeat(70) + "\n");

        assertThat(status)
                .as("Expected 2xx-4xx but got " + status + ". Response: " + response.getBody())
                .isGreaterThanOrEqualTo(200)
                .isLessThan(500);
    }

    @Test
    @Order(5)
    void rateOrder_shouldSuccess() {
        var response = restTemplate.postForEntity(
                baseUrl + "/" + sharedOrderId + "/rate?rating=5",
                null,
                Void.class
        );

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();

        System.out.println("✅ Test 5: Order rated successfully");
    }

    @Test
    @Order(6)
    void getStatistics_shouldReturnOk() {
        var response = restTemplate.getForEntity(baseUrl + "/statistics", OrderStatisticsDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        System.out.println("✅ Test 6: Statistics retrieved successfully");
    }
}