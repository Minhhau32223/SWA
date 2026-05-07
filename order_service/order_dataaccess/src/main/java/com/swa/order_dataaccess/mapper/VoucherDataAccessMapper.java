package com.swa.order_dataaccess.mapper;

import com.swa.order_dataaccess.entity.VoucherEntity;
import com.swa.order_domain_core.entity.Voucher;
import com.swa.order_domain_core.value_object.VoucherId;
import com.swa.order_domain_core.value_object.DiscountType;
import org.springframework.stereotype.Component;

@Component
public class VoucherDataAccessMapper {

    public VoucherEntity voucherToVoucherEntity(Voucher voucher) {
        if (voucher == null) return null;

        return VoucherEntity.builder()
                .id(voucher.getId() != null ? voucher.getId().getValue() : null)
                .code(voucher.getCode())
                .discountType(voucher.getType())
                .discountValue(voucher.getValue())
                .validFrom(voucher.getValidFrom())
                .validTo(voucher.getValidTo())
                .build();
    }

    public Voucher voucherEntityToVoucher(VoucherEntity entity) {
        if (entity == null) return null;

        Voucher voucher = Voucher.builder()
                .code(entity.getCode())
                .type(entity.getDiscountType() != null ? entity.getDiscountType() : DiscountType.FIXED)
                .value(entity.getDiscountValue())
                .validFrom(entity.getValidFrom())
                .validTo(entity.getValidTo())
                .build();

        if (entity.getId() != null) {
            voucher.setId(new VoucherId(entity.getId()));
        }

        return voucher;
    }
}
