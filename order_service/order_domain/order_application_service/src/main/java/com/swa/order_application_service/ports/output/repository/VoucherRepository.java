package com.swa.order_application_service.ports.output.repository;

import com.swa.order_domain_core.entity.Voucher;

import java.util.Optional;

public interface VoucherRepository {
    Optional<Voucher> findVoucherByCode(String code);
}
