package io.knowledge_copilot.data.dto.request;

import java.util.Map;

public record RerankDocumentDto(String id,
                                String text,
                                Map<String, Object> metadata) {
}