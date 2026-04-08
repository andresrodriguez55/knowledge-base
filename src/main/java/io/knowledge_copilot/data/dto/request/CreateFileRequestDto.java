package io.knowledge_copilot.data.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Collection;

public record CreateFileRequestDto(@NotEmpty String name,
                                   @NotNull @Min(0) Long size,
                                   @Positive Long storageObjectId,
                                   @NotEmpty Collection<String> ldapGroupNameCollection,
                                   Collection<Long> tagIdCollection,
                                   Collection<Long> externalLdapGroupIdCollection) {
}
