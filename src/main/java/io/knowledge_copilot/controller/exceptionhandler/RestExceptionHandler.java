package io.knowledge_copilot.controller.exceptionhandler;

import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.knowledge_copilot.data.dto.response.ApiResponseDto;
import io.knowledge_copilot.service.exception.BusinessException;
import jakarta.validation.ValidationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class RestExceptionHandler {
    @ExceptionHandler
    public ResponseEntity<ApiResponseDto<ExceptionResult<Map<String, String>>>>
    handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        Map<String, String> errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (o, n) -> o));

        return new ResponseEntity<>(
                ApiResponseDto.build(
                        new ExceptionResult<>(
                                ExceptionType.VALIDATION_EXCEPTION.name(),
                                errors)),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    public ResponseEntity<ApiResponseDto<ExceptionResult<String>>>
    handleValidationException(ValidationException exception) {
        return new ResponseEntity<>(
                ApiResponseDto.build(
                        new ExceptionResult<>(
                                ExceptionType.VALIDATION_EXCEPTION.name(),
                                exception.getMessage())),
                HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler
    public ResponseEntity<ApiResponseDto<ExceptionResult<String>>>
    handleBusinessException(BusinessException exception) {
        return new ResponseEntity<>(
                ApiResponseDto.build(
                        new ExceptionResult<>(
                                ExceptionType.VALIDATION_EXCEPTION.name(),
                                exception.getMessage())),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler
    public ResponseEntity<ApiResponseDto<ExceptionResult<String>>>
    handleDataIntegrityViolationException(DataIntegrityViolationException exception) {
        return new ResponseEntity<>(
                ApiResponseDto.build(
                        new ExceptionResult<>(
                                ExceptionType.DATA_INTEGRITY_VIOLATION_EXCEPTION.name(),
                                exception.getMessage())),
                HttpStatus.CONFLICT);
    }

    @ExceptionHandler
    public ResponseEntity<ApiResponseDto<ExceptionResult<String>>>
    handleRuntimeException(RuntimeException exception) {
        return new ResponseEntity<>(
                ApiResponseDto.build(
                        new ExceptionResult<>(
                                ExceptionType.RUNTIME_EXCEPTION.name(),
                                exception.getMessage())),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler
    public ResponseEntity<ApiResponseDto<ExceptionResult<String>>>
    handleRequestNotPermitted(RequestNotPermitted exception) {
        return new ResponseEntity<>(
                ApiResponseDto.build(
                        new ExceptionResult<>(
                                ExceptionType.RATE_LIMIT_EXCEPTION.name(),
                                exception.getMessage())),
                HttpStatus.TOO_MANY_REQUESTS);
    }

    @ExceptionHandler
    public ResponseEntity<ApiResponseDto<ExceptionResult<String>>>
    handleBulkheadFullException(BulkheadFullException exception) {
        return new ResponseEntity<>(
                ApiResponseDto.build(
                        new ExceptionResult<>(
                                ExceptionType.RATE_LIMIT_EXCEPTION.name(),
                                exception.getMessage())),
                HttpStatus.TOO_MANY_REQUESTS);
    }

    @ExceptionHandler
    public ResponseEntity<ApiResponseDto<ExceptionResult<String>>>
    handleAuthorizationDeniedException(AuthorizationDeniedException exception) {
        return new ResponseEntity<>(
                ApiResponseDto.build(
                        new ExceptionResult<>(
                                ExceptionType.AUTHORIZATION_EXCEPTION.name(),
                                exception.getMessage())),
                HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler
    public ResponseEntity<ApiResponseDto<ExceptionResult<String>>>
    handleAuthenticationException(AuthenticationException exception) {
        return new ResponseEntity<>(
                ApiResponseDto.build(
                        new ExceptionResult<>(
                                ExceptionType.AUTHENTICATION_EXCEPTION.name(),
                                exception.getMessage())),
                HttpStatus.UNAUTHORIZED);
    }
}