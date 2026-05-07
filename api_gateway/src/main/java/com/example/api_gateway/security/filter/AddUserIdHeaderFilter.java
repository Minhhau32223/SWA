package com.example.api_gateway.security.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AddUserIdHeaderFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Lấy userId từ exchange attributes
        String userId = exchange.getAttribute("X-User-Id");
        String userName = exchange.getAttribute("X-User-Name");
        String userRoles = exchange.getAttribute("X-User-Roles");

        // Build request mới với headers
        ServerHttpRequest.Builder requestBuilder = exchange.getRequest().mutate();

        requestBuilder.header("X-User-Id", userId);
        requestBuilder.header("X-User-Name", userName);
        requestBuilder.header("X-User-Roles", userRoles);

        ServerHttpRequest request = requestBuilder.build();
        return chain.filter(exchange.mutate().request(request).build());
    }

    @Override
    public int getOrder() {
        return -1; // Execute before routing
    }
}