package io.knowledge_copilot.data.dto.response;

public record GetAllVectorTagResponseDto(String id,
                                         String text,
                                         Double score) {
}
