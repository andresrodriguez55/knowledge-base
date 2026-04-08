package io.knowledge_copilot.data.dto.response;

public record GetAllVectorChunkResponseDto(String id,
                                           String text,
                                           Double score,
                                           Long fileChunkId,
                                           String filename) {
}
