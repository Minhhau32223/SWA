package com.swa.order_domain_core.value_object;

import lombok.Value;
import java.util.UUID;

@Value
public class RestaurantId {
    UUID value;

    public static RestaurantId generate() {
        return new RestaurantId(UUID.randomUUID());
    }
}
