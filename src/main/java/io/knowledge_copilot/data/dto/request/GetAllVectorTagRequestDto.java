package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;

public record GetAllVectorTagRequestDto(@NotEmpty String query,
                                        int topK,
                                        double threshold) {
}
