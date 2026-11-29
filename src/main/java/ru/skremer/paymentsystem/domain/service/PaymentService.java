package ru.skremer.paymentsystem.domain.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.skremer.paymentsystem.api.dto.CreatePaymentRequest;
import ru.skremer.paymentsystem.api.dto.PaymentDto;
import ru.skremer.paymentsystem.api.mapper.PaymentMapper;
import ru.skremer.paymentsystem.domain.common.PaymentStatus;
import ru.skremer.paymentsystem.domain.entity.PaymentEntity;
import ru.skremer.paymentsystem.domain.entity.UserEntity;
import ru.skremer.paymentsystem.domain.kafka.PaymentEventPublisher;
import ru.skremer.paymentsystem.domain.repository.PaymentRepository;
import ru.skremer.paymentsystem.domain.repository.UserRepository;

import java.time.Duration;

@Service
@AllArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final PaymentMapper paymentMapper;
    private final RedisTemplate<String, PaymentDto> paymentRedisTemplate;
    private final PaymentEventPublisher paymentEventPublisher;

    @Transactional
    public PaymentDto createPayment(CreatePaymentRequest request) {
        UserEntity user = findByIdUserOrThrow(request.userId());

        PaymentEntity paymentEntity = new PaymentEntity(
                user,
                request.amount()
        );

        PaymentEntity savedPaymentEntity = paymentRepository.save(paymentEntity);
        log.info("Payment created: id={}", savedPaymentEntity.getId());

        paymentEventPublisher.publishPaymentCreated(savedPaymentEntity);

        return paymentMapper.entityToDto(savedPaymentEntity);
    }

    @Transactional(readOnly = true)
    public PaymentDto findPaymentById(Long id) {
        PaymentDto foundInCachePayment = paymentRedisTemplate.opsForValue().get(id.toString());

        if (foundInCachePayment != null) {
            log.info("Payment found in cache: id={}", foundInCachePayment);
            return foundInCachePayment;
        }

        PaymentEntity paymentEntity = findByIdPaymentOrThrow(id);

        PaymentDto paymentDto = paymentMapper.entityToDto(paymentEntity);

        paymentRedisTemplate.opsForValue().set(id.toString(), paymentDto, Duration.ofSeconds(30));

        return paymentDto;
    }

    @Transactional
    public PaymentDto confirmPayment(Long id) {
        PaymentEntity paymentEntity = findByIdPaymentOrThrow(id);

        if (paymentEntity.getStatus() != PaymentStatus.NEW) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment status must be new");
        }

        paymentEntity.setStatus(PaymentStatus.SUCCEEDED);
        PaymentEntity savedPayment = paymentRepository.save(paymentEntity);
        log.info("Payment has been confirmed: id={}", id);

        paymentRedisTemplate.delete(id.toString());

        paymentEventPublisher.publishPaymentSucceeded(savedPayment);

        return paymentMapper.entityToDto(paymentEntity);
    }

    private UserEntity findByIdUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User with id=" + id + " not found"));
    }

    private PaymentEntity findByIdPaymentOrThrow(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment with id=" + id + " not found"));
    }
}
