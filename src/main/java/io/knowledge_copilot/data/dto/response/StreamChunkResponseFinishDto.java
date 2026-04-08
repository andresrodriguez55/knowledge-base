package io.knowledge_copilot.data.dto.response;

public record StreamChunkResponseFinishDto(String message)
        implements StreamChunkResponseContentDto {
}
