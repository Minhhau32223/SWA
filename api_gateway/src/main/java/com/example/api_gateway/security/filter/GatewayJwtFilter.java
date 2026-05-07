package com.example.api_gateway.security.filter;

import com.example.api_gateway.security.jwt.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class GatewayJwtFilter implements GlobalFilter, Ordered {

    private final JwtTokenProvider jwtTokenProvider;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // Skip filter for public endpoints
        if (shouldNotFilter(path)) {
            return chain.filter(exchange);
        }

        try {
            String jwt = getJwtFromRequest(exchange);

            if (StringUtils.hasText(jwt) && JwtTokenProvider.validateToken(jwt, jwtSecret)) {
                Claims claims = JwtTokenProvider.getClaims(jwt, jwtSecret);
                String userId = claims.getSubject();
                String username = claims.get("username", String.class);
                Object rolesObj = claims.get("roles");
                List<String> roles = Collections.emptyList();

                if (rolesObj instanceof List<?>) {
                    roles = ((List<?>) rolesObj)
                            .stream()
                            .map(Object::toString)
                            .toList();
                }

                // Lưu thông tin vào exchange attributes
                exchange.getAttributes().put("X-User-Id", userId);
                exchange.getAttributes().put("X-User-Name", username != null ? username : "Unknown");
                exchange.getAttributes().put("X-User-Roles", String.join(",", roles));

                log.debug("Set authentication for user: {} (roles: {})", username, roles);

                return chain.filter(exchange);
            } else {
                // Token không hợp lệ
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
        } catch (Exception ex) {
            log.error("Could not validate JWT token", ex);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -2; // Execute before AddUserIdHeaderFilter
    }

    private boolean shouldNotFilter(String path) {
        return path.startsWith("/auth/") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/swagger-ui") ||
                path.equals("/swagger-ui.html") ||
                path.startsWith("/actuator/health") ||
                path.startsWith("/actuator/info") ||
                path.startsWith("/actuator/cache") ||
                path.equals("/error");
    }

    private String getJwtFromRequest(ServerWebExchange exchange) {
        String bearerToken = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}