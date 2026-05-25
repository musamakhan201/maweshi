package com.maweshi.exception;

import com.maweshi.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;

import java.time.Instant;

public final class ErrorResponseFactory {

    private ErrorResponseFactory() {
    }

    public static ApiErrorResponse create(HttpStatus status, String message, String path) {
        return ApiErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .message(message)
                .path(path)
                .build();
    }
}
