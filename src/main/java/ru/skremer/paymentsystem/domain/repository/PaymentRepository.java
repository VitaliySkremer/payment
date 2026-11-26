package ru.skremer.paymentsystem.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skremer.paymentsystem.domain.entity.PaymentEntity;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
}
