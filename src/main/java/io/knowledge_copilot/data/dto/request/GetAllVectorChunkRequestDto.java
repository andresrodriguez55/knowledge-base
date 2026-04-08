package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.Collection;

public record GetAllVectorChunkRequestDto(@NotEmpty String query,
                                          int topK,
                                          double threshold,
                                          Collection<String> ldapGroupNameCollection,
                                          Collection<String> tagNameCollection,
                                          Collection<String> keywordCollection) {
}
