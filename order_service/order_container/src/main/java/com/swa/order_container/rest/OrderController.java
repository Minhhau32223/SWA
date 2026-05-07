package com.swa.order_container.rest;

import com.swa.order_application_service.dto.request.CreateOrderCommand;
import com.swa.order_application_service.dto.response.CreateOrderResponse;
import com.swa.order_application_service.dto.response.OrderDto;
import com.swa.order_application_service.dto.response.OrderStatisticsDto;
import com.swa.order_application_service.ports.input.service.OrderApplicationService;
import com.swa.order_domain_core.exception.OrderDomainException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderApplicationService orderApplicationService;

    @PostMapping
    public ResponseEntity<CreateOrderResponse> createOrder(
            @Valid @RequestBody CreateOrderCommand createOrderCommand) {
        CreateOrderResponse response = orderApplicationService.createOrder(createOrderCommand);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public void updateOrder(@PathVariable UUID id, @RequestBody List<CreateOrderCommand.OrderItemDto> items) {
        orderApplicationService.updateOrder(id, items);
    }

    @GetMapping("/{id}")
    public List<OrderDto> getOrders(@PathVariable UUID id) {
        return orderApplicationService.getOrdersByCustomer(id);
    }

    @GetMapping("/statistics")
    public OrderStatisticsDto getStatistics() {
        return orderApplicationService.getStatistics();
    }

    @PostMapping("/{id}/voucher")
    public ResponseEntity<Map<String, String>> applyVoucher(
            @PathVariable UUID id,
            @RequestParam String code) {
        try {
            orderApplicationService.applyVoucher(id, code);
            return ResponseEntity.ok().build();
        } catch (OrderDomainException e) {
            Map<String, String> error = Map.of(
                    "error", "Bad Request",
                    "message", e.getMessage()
            );
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{id}/rate")
    public void rateOrder(@PathVariable UUID id, @RequestParam int rating) {
        orderApplicationService.rateOrder(id, rating);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Void> approveOrder(@PathVariable UUID id) {
        orderApplicationService.approveOrder(id);
        return ResponseEntity.ok().build();
    }

}
