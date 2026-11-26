package ru.skremer.paymentsystem.api.mapper;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import ru.skremer.paymentsystem.api.dto.UserDto;
import ru.skremer.paymentsystem.domain.entity.UserEntity;

@Component
@AllArgsConstructor
public class UserMapper {

    private final PaymentMapper paymentMapper;

    public UserDto entityToDto(UserEntity entity) {
        return new UserDto(
                entity.getId(),
                entity.getEmail(),
                entity.getPayments().stream()
                        .map(paymentMapper::entityToDto)
                        .toList()
        );
    }
}
