package ru.skremer.paymentsystem.api.mapper;

import org.springframework.stereotype.Component;
import ru.skremer.paymentsystem.api.dto.PaymentDto;
import ru.skremer.paymentsystem.domain.entity.PaymentEntity;

@Component
public class PaymentMapper {
    public PaymentDto entityToDto(PaymentEntity entity) {
        return new PaymentDto(
                entity.getId(),
                entity.getUser().getId(),
                entity.getAmount(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
