package io.knowledge_copilot.data.dto.response;

import java.time.Instant;

public record ApiResponseDto<T>(T data, Instant timestamp) {
    public static <T> ApiResponseDto<T> build(T data) {
        return new ApiResponseDto<T>(data, Instant.now());
    }

    public static ApiResponseDto<Void> empty() {
        return new ApiResponseDto<>(null, Instant.now());
    }
}
