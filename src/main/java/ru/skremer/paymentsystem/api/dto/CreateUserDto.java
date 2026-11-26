package ru.skremer.paymentsystem.api.dto;

import jakarta.validation.constraints.NotNull;

public record CreateUserDto(
        @NotNull String email
) {
}
