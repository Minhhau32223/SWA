package com.swa.order_domain_core.value_object;

import lombok.Value;

import java.util.UUID;

@Value
public class VoucherId {
    UUID value;

    public static VoucherId generate() {
        return new VoucherId(UUID.randomUUID());
    }
}
