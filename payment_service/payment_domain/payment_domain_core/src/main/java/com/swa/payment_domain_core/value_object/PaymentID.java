package com.swa.payment_domain_core.value_object;

import java.util.UUID;
import lombok.Getter;
import lombok.EqualsAndHashCode;

@Getter
@EqualsAndHashCode
public class PaymentID {

    private final UUID id;

    // Constructor nhan UUID
    public PaymentID(UUID id) {
        this.id = id;
    }
    public PaymentID(String id) {
        this.id= UUID.fromString(id);
    }

    // Tao ID moi ngau nhien
    public static PaymentID create() {
        return new PaymentID(UUID.randomUUID());
    }

    public UUID getValue() {
        return id;
    }
}
