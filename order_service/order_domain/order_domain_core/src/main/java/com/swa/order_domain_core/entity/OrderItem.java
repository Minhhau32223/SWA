package com.swa.order_domain_core.entity;

import com.swa.order_domain_core.value_object.Money;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class OrderItem {
    private final UUID productId;
    private final int quantity;
    private final Money price;

    public Money getSubTotal() {
        return new Money(price.getAmount().multiply(BigDecimal.valueOf(quantity)));
    }
}
