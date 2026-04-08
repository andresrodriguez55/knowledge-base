package io.knowledge_copilot.search.data.dto;

public record GetAllBm25ResponseDto(Long fileChunkId,
                                    String filename,
                                    String text,
                                    Float score) {
}
