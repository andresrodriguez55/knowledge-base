package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import java.io.InputStream;

public record UploadStorageObjectRequestDto(@NotEmpty String filename,
                                            @NotEmpty String contentType,
                                            InputStream inputStream,
                                            @Positive long contentLength,
                                            @NotEmpty String bucketName) {
}
