package com.example.api_gateway.security.filter;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class ResponseCacheFilter implements GlobalFilter, Ordered {

    private final CacheManager cacheManager;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!HttpMethod.GET.equals(exchange.getRequest().getMethod())) {
            return chain.filter(exchange);
        }

        String path = exchange.getRequest().getURI().getPath();
        if (shouldNotCache(path)) {
            return chain.filter(exchange);
        }

        Object userIdObj = exchange.getAttribute("X-User-Id");
        String userId = userIdObj != null ? userIdObj.toString() : "anonymous";

        String cacheKey = generateCacheKey(exchange, userId);

        Cache cache = cacheManager.getCache("gatewayCache");
        if (cache == null) {
            return chain.filter(exchange);
        }

        try {
            Cache.ValueWrapper wrapper = cache.get(cacheKey);
            if (wrapper != null && wrapper.get() != null) {
                String cachedResponse = wrapper.get().toString();
                return writeCachedResponse(exchange, cachedResponse);
            }
        } catch (Exception ignored) {
        }

        return cacheAndForwardResponse(exchange, chain, cache, cacheKey);
    }

    @Override
    public int getOrder() {
        return -2; // Phải chạy TRƯỚC NettyWriteResponseFilter (order = -1)
    }

    private String generateCacheKey(ServerWebExchange exchange, String userId) {
        String path = exchange.getRequest().getURI().getPath();
        String query = exchange.getRequest().getURI().getQuery();
        String key = path + (query != null ? "?" + query : "");
        if (userId != null && !userId.isEmpty() && !"anonymous".equals(userId)) {
            key = userId + ":" + key;
        }
        return key;
    }

    private boolean shouldNotCache(String path) {
        return path.startsWith("/auth/") ||
                path.startsWith("/actuator/") ||
                path.startsWith("/statistics/") ||
                path.contains("/approve") ||
                path.contains("/rate");
    }

    private Mono<Void> writeCachedResponse(ServerWebExchange exchange, String cachedBody) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.OK);
        response.getHeaders().add("X-Cache-Status", "HIT");
        response.getHeaders().add("Content-Type", "application/json");

        byte[] bytes = cachedBody.getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    private Mono<Void> cacheAndForwardResponse(ServerWebExchange exchange, GatewayFilterChain chain,
                                               Cache cache, String cacheKey) {
        ServerHttpResponse originalResponse = exchange.getResponse();
        DataBufferFactory bufferFactory = originalResponse.bufferFactory();

        ServerHttpResponseDecorator decoratedResponse = new ServerHttpResponseDecorator(originalResponse) {
            @Override
            public Mono<Void> writeWith(org.reactivestreams.Publisher<? extends DataBuffer> body) {
                if (body instanceof Flux) {
                    Flux<? extends DataBuffer> fluxBody = (Flux<? extends DataBuffer>) body;

                    return super.writeWith(fluxBody.collectList().map(dataBuffers -> {
                        DataBufferFactory factory = new DefaultDataBufferFactory();
                        DataBuffer joinedBuffer = factory.join(dataBuffers);

                        byte[] content = new byte[joinedBuffer.readableByteCount()];
                        joinedBuffer.read(content);
                        DataBufferUtils.release(joinedBuffer);

                        HttpStatusCode statusCode = getStatusCode();
                        if (HttpStatus.OK.equals(statusCode)) {
                            try {
                                String responseBody = new String(content, StandardCharsets.UTF_8);
                                cache.put(cacheKey, responseBody);
                                getDelegate().getHeaders().add("X-Cache-Status", "MISS");
                            } catch (Exception ignored) {
                            }
                        }

                        return bufferFactory.wrap(content);
                    }));
                }
                return super.writeWith(body);
            }
        };

        return chain.filter(exchange.mutate().response(decoratedResponse).build());
    }
}
