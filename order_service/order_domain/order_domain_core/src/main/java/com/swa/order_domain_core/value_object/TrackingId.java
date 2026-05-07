package com.swa.order_domain_core.value_object;

import lombok.Value;
import java.util.UUID;

@Value
public class TrackingId {
    UUID value;

    public static TrackingId generate() {
        return new TrackingId(UUID.randomUUID());
    }
}

