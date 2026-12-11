package com.inventory.dto;

import java.time.Instant;
import org.springframework.http.HttpStatus;

/**
 * Standard response envelope returned by every REST endpoint.
 */
public record ApiResponse<T>(
        boolean success,
        int statusCode,
        String status,
        String message,
        T data,
        Instant timestamp
) {
    public static <T> ApiResponse<T> ok(String message, T data) {
        return of(true, HttpStatus.OK, message, data);
    }

    public static <T> ApiResponse<T> created(String message, T data) {
        return of(true, HttpStatus.CREATED, message, data);
    }

    public static <T> ApiResponse<T> error(HttpStatus httpStatus, String message, T errorDetails) {
        return of(false, httpStatus, message, errorDetails);
    }

    private static <T> ApiResponse<T> of(boolean success, HttpStatus httpStatus, String message, T data) {
        return new ApiResponse<>(
                success,
                httpStatus.value(),
                httpStatus.getReasonPhrase(),
                message,
                data,
                Instant.now()
        );
    }
}
