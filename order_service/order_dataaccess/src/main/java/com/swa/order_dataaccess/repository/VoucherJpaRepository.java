package com.swa.order_dataaccess.repository;

import com.swa.order_dataaccess.entity.VoucherEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface VoucherJpaRepository extends JpaRepository<VoucherEntity, UUID> {
    Optional<VoucherEntity> findByCode(String code);
}
