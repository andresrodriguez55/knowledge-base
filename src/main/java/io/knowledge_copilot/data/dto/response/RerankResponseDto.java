package io.knowledge_copilot.data.dto.response;

import java.util.List;

public record RerankResponseDto(String model,
                                String query,
                                Integer totalDocuments,
                                Integer returnedDocuments,
                                List<RerankResultDto> results) {
}