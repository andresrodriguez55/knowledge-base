package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.response.RerankResponseDto;
import io.knowledge_copilot.data.dto.response.RerankedChunkDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class RerankResponseMapper {
    public List<RerankedChunkDto> toChunks(RerankResponseDto response) {
        return response.results().stream()
                .map(result -> new RerankedChunkDto(
                        parseLong(result.id()),
                        getString(result.metadata(), "filename"),
                        result.text(),
                        result.score()))
                .toList();
    }

    private Long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (Exception ex) {
            return null;
        }
    }

    private String getString(Map<String, Object> metadata, String key) {
        if (metadata == null || metadata.get(key) == null) {
            return null;
        }
        return String.valueOf(metadata.get(key));
    }
}
