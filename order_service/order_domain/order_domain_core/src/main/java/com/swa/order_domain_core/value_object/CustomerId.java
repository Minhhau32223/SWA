package com.swa.order_domain_core.value_object;

import lombok.Value;
import java.util.UUID;

@Value
public class CustomerId {
    UUID value;

    public static CustomerId generate() {
        return new CustomerId(UUID.randomUUID());
    }
}
