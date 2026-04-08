package io.knowledge_copilot.data.dto.response;

import org.springframework.core.io.InputStreamResource;

public record DownloadFileResponseDto(String filename, Long size, InputStreamResource inputStreamResource) {
}
