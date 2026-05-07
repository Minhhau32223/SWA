package com.swa.order_domain_core.value_object;

import lombok.Value;
import java.util.UUID;

@Value
public class OrderId {
    UUID value;

    public static OrderId generate() {
        return new OrderId(UUID.randomUUID());
    }
}

