package com.swa.user_domain_core.value_object;

import lombok.Value;

import java.util.UUID;

@Value
public class UserId {

    UUID value;

    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }
}
