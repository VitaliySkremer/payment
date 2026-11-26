package ru.skremer.paymentsystem.exception.dto;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public record ApiErrorDto(
        int status,
        String message,
        LocalDateTime timestamp
) {
}
