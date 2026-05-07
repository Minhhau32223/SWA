package com.swa.order_domain_core.entity;

import com.swa.order_domain_core.value_object.DiscountType;
import com.swa.order_domain_core.value_object.Money;
import com.swa.order_domain_core.value_object.VoucherId;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Voucher extends AggregateRoot<VoucherId> {
    private String code;
    private DiscountType type;
    private BigDecimal value;
    private Instant validFrom;
    private Instant validTo;

    public boolean isValidNow() {
        Instant now = Instant.now();
        return now.isAfter(validFrom) && now.isBefore(validTo);
    }

    public Money calculateDiscount(Money orderTotal) {
        if (type == DiscountType.PERCENTAGE) {
            return new Money(orderTotal.getAmount()
                    .multiply(value)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        } else {
            return new Money(value);
        }
    }
}

