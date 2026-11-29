package ru.skremer.paymentsystem.domain.kafka.events;

public enum PaymentEventType {
    PAYMENT_CREATED,
    PAYMENT_SUCCEEDED,
    PAYMENT_FAILED
}
