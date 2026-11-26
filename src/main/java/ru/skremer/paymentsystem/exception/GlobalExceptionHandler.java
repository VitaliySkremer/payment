package ru.skremer.paymentsystem.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import ru.skremer.paymentsystem.exception.dto.ApiErrorDto;

import java.time.LocalDateTime;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDto> handleException(Exception exception) {
        log.error("Handling Exception", exception);

        return buildException(exception.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiErrorDto> handleResponseStatusException(ResponseStatusException exception) {
        log.error("Handling ResponseStatusException", exception);

        return buildException(exception.getMessage(), HttpStatus.valueOf(exception.getStatusCode().value()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDto> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        log.error("Handling MethodArgumentNotValidException", exception);

        return buildException(exception.getMessage(), HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<ApiErrorDto> buildException(String message, HttpStatus status) {
        ApiErrorDto body = new ApiErrorDto(
                status.value(),
                message,
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(status.value())
                .body(body);
    }
}
