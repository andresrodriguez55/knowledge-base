package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record CreateChunkVectorRequestDto(@NotEmpty String vectorId,
                                          @NotNull @Positive Long fileId,
                                          @NotEmpty String filename,
                                          @NotEmpty Set<String> ldapGroupNameSet,
                                          Set<String> tagNameSet,
                                          @NotEmpty String content) {
}