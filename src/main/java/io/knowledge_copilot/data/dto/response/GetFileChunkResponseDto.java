package io.knowledge_copilot.data.dto.response;

public record GetFileChunkResponseDto(Long id, String filename, String content, Long fileId) {
}
