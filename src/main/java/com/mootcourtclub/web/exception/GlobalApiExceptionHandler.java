package com.mootcourtclub.web.exception;

import com.mootcourtclub.web.dto.response.ApiErrorResponse;
import com.mootcourtclub.web.util.CommonConstants;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Slf4j
@RestControllerAdvice(basePackages = "com.mootcourtclub.web.controller.api")
@RequiredArgsConstructor
public class GlobalApiExceptionHandler {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");

    private final MessageSource messageSource;

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiErrorResponse> handleAppException(AppException ex, HttpServletRequest request) {
        String resolvedMessage = resolveMessage(ex.getErrorCode(), ex.getArgs());
        log.warn("API business error [{}] at {}: {}", ex.getErrorCode(), request.getRequestURI(), resolvedMessage);
        return buildErrorResponse(ex.getHttpStatus(), ex.getErrorCode(), resolvedMessage, request.getRequestURI(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        List<ApiErrorResponse.FieldErrorDetail> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::toFieldErrorDetail)
                .toList();

        String resolvedMessage = resolveMessage(CommonConstants.E_VALIDATION_FAILED);
        log.warn("API validation error at {}: {} field(s) invalid", request.getRequestURI(), fieldErrors.size());
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                CommonConstants.E_VALIDATION_FAILED,
                resolvedMessage,
                request.getRequestURI(),
                fieldErrors
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {
        String resolvedMessage = resolveMessage(CommonConstants.E_VALIDATION_FAILED);
        log.warn("API invalid parameter type at {}: {}", request.getRequestURI(), ex.getMessage());
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                CommonConstants.E_VALIDATION_FAILED,
                resolvedMessage,
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse> handleMaxUploadSize(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request
    ) {
        String resolvedMessage = resolveMessage(CommonConstants.E_FILE_TOO_LARGE);
        log.warn("API upload size exceeded at {}: {}", request.getRequestURI(), ex.getMessage());
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                CommonConstants.E_FILE_TOO_LARGE,
                resolvedMessage,
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        String resolvedMessage = resolveMessage(CommonConstants.E_RESOURCE_NOT_FOUND);
        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                CommonConstants.E_RESOURCE_NOT_FOUND,
                resolvedMessage,
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiErrorResponse> handleDataAccessException(
            DataAccessException ex,
            HttpServletRequest request
    ) {
        log.error("API database error [{}] at {}", CommonConstants.DE_DATABASE_ERROR, request.getRequestURI(), ex);
        String resolvedMessage = resolveMessage(CommonConstants.DE_DATABASE_ERROR);
        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                CommonConstants.DE_DATABASE_ERROR,
                resolvedMessage,
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("API unexpected error [{}] at {}", CommonConstants.DE_SYSTEM_ERROR, request.getRequestURI(), ex);
        String resolvedMessage = resolveMessage(CommonConstants.DE_SYSTEM_ERROR);
        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                CommonConstants.DE_SYSTEM_ERROR,
                resolvedMessage,
                request.getRequestURI(),
                null
        );
    }

    private ApiErrorResponse.FieldErrorDetail toFieldErrorDetail(FieldError error) {
        return ApiErrorResponse.FieldErrorDetail.builder()
                .field(error.getField())
                .message(error.getDefaultMessage())
                .build();
    }

    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
            HttpStatus status,
            String errorCode,
            String message,
            String path,
            List<ApiErrorResponse.FieldErrorDetail> fieldErrors
    ) {
        ApiErrorResponse body = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .errorCode(errorCode)
                .message(message)
                .path(path)
                .fieldErrors(fieldErrors)
                .build();
        return ResponseEntity.status(status).body(body);
    }

    private String resolveMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, DEFAULT_LOCALE);
    }
}
