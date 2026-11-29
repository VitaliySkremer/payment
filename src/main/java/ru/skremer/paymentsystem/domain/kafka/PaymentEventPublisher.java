package ru.skremer.paymentsystem.domain.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.skremer.paymentsystem.domain.entity.PaymentEntity;
import ru.skremer.paymentsystem.domain.kafka.events.PaymentEvent;
import ru.skremer.paymentsystem.domain.kafka.events.PaymentEventType;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventPublisher {
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @Value("${app.kafka.topics.payments}")
    private String topic;

    public void publishPaymentCreated(PaymentEntity payment) {
        publish(payment, PaymentEventType.PAYMENT_CREATED);
    }

    public void publishPaymentSucceeded(PaymentEntity payment) {
        publish(payment, PaymentEventType.PAYMENT_SUCCEEDED);
    }

    private void publish(PaymentEntity payment, PaymentEventType eventType) {
        PaymentEvent event = new PaymentEvent(
                UUID.randomUUID(),
                eventType,
                payment.getId(),
                LocalDateTime.now(),
                payment.getAmount(),
                payment.getUser().getId(),
                payment.getStatus().name()
        );

        kafkaTemplate.send(topic, payment.getId().toString(), event);

        log.info("Published event {} for payment {}", event, payment.getId());
    }
}
