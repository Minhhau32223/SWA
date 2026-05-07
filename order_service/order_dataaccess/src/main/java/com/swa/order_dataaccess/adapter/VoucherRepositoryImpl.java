package com.swa.order_dataaccess.adapter;

import com.swa.order_application_service.ports.output.repository.VoucherRepository;
import com.swa.order_dataaccess.mapper.VoucherDataAccessMapper;
import com.swa.order_dataaccess.repository.VoucherJpaRepository;
import com.swa.order_domain_core.entity.Voucher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class VoucherRepositoryImpl implements VoucherRepository {
    private final VoucherJpaRepository voucherJpaRepository;
    private final VoucherDataAccessMapper voucherDataAccessMapper;
    @Override
    public Optional<Voucher> findVoucherByCode(String code) {
        return voucherJpaRepository.findByCode(code)
                .map(voucherDataAccessMapper::voucherEntityToVoucher);
    }
}
