package io.knowledge_copilot.data.dto.response;

public record UploadStorageObjectResponseDto(
        Long id,
        String filename,
        String bucketName) {
}
