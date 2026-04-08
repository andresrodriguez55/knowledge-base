package io.knowledge_copilot.data.dto.request;

import java.util.Set;

public record UploadMetadataRequestDto(Set<Long> tagIdSet,
                                        Set<Long> externalLdapGroupIdSet) {
}
