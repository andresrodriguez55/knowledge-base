package io.knowledge_copilot.data.dto.response;

import java.util.Map;

public record RerankResultDto(Integer index,
                              Double score,
                              String id,
                              String text,
                              Map<String, Object> metadata) {
}