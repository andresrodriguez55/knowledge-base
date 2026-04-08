package io.knowledge_copilot.data.dto.request;

import java.util.List;

public record RerankRequestDto(String query,
                               List<RerankDocumentDto> documents,
                               Integer topN,
                               Boolean returnDocuments,
                               Boolean normalize) {
}