package io.knowledge_copilot.data.dto.response;

public record RerankedChunkDto(Long fileChunkId,
                               String filename,
                               String text,
                               Double score) {
}
