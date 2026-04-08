package io.knowledge_copilot.data.dto.request;

public record CreateFileChunkRequestDto(Long fileId, String content, String vectorId) {
}
