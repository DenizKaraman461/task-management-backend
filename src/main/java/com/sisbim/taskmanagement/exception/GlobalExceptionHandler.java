package com.sisbim.taskmanagement.exception;

import com.sisbim.taskmanagement.result.ServiceResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ServiceResult<Void>> handleValidationErrors(
            MethodArgumentNotValidException exception
    ) {
        String message = exception
                .getBindingResult()
                .getFieldErrors()
                .get(0)
                .getDefaultMessage();

        ServiceResult<Void> result = ServiceResult.failure(
                message,
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ServiceResult<Void>> handleInvalidJsonOrEnum(
            HttpMessageNotReadableException exception
    ) {
        ServiceResult<Void> result = ServiceResult.failure(
                "Request body geçersiz veya enum değeri hatalı",
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ServiceResult<Void>> handleGeneralException(
            Exception exception
    ) {
        ServiceResult<Void> result = ServiceResult.failure(
                "Beklenmeyen bir hata oluştu",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }
}