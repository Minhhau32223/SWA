package com.swa.order_domain_core.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class AggregateRoot<T> {
    private T id;
}
