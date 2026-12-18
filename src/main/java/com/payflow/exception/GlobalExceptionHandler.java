package com.payflow.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiErrorResponse> handleValidationException(
                        MethodArgumentNotValidException ex, HttpServletRequest request) {

                String message = ex.getBindingResult() // retrieve the validation results
                                .getFieldErrors() // retrieves erros associated with individual fields
                                .get(0) // gets the first validation error
                                .getDefaultMessage(); // gets the validation message

                ApiErrorResponse apiErrorResponse = new ApiErrorResponse(LocalDateTime.now(), 400, "Bad Request",
                                message,
                                request.getRequestURI());

                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiErrorResponse);
        }

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex,
                        HttpServletRequest request) {

                ApiErrorResponse apiErrorResponse = new ApiErrorResponse(LocalDateTime.now(), 404, "Not Found",
                                ex.getMessage(),
                                request.getRequestURI());

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiErrorResponse);
        }

        @ExceptionHandler(InsufficientFundsException.class)
        public ResponseEntity<ApiErrorResponse> handleInsufficientFundsException(InsufficientFundsException ex,
                        HttpServletRequest request) {

                ApiErrorResponse apiErrorResponse = new ApiErrorResponse(LocalDateTime.now(), 400, "Bad Request",
                                ex.getMessage(),
                                request.getRequestURI());

                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiErrorResponse);
        }

        @ExceptionHandler(DuplicateReferenceException.class)
        public ResponseEntity<ApiErrorResponse> handleDuplicateReferenceException(DuplicateReferenceException ex,
                        HttpServletRequest request) {

                ApiErrorResponse apiErrorResponse = new ApiErrorResponse(LocalDateTime.now(), 409, "Conflict",
                                ex.getMessage(),
                                request.getRequestURI());

                return ResponseEntity.status(HttpStatus.CONFLICT).body(apiErrorResponse);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiErrorResponse> handleUnexpectedException(
                        Exception ex,
                        HttpServletRequest request) {

                ApiErrorResponse apiErrorResponse = new ApiErrorResponse(
                                LocalDateTime.now(),
                                500,
                                "Internal Server Error",
                                "An unexpected error occurred.",
                                request.getRequestURI());

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(apiErrorResponse);
        }
}
