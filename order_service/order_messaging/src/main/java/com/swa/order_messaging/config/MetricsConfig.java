package com.swa.order_messaging.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public Counter orderCreatedCounter(MeterRegistry registry) {
        return Counter.builder("orders_created_total")
                .description("Total number of successfully created orders")
                .register(registry);
    }

    @Bean
    public Counter orderFailedCounter(MeterRegistry registry) {
        return Counter.builder("orders_failed_total")
                .description("Total number of failed orders (Kafka publish failure)")
                .register(registry);
    }
}
