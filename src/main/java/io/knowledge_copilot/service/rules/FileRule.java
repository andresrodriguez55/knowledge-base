package io.knowledge_copilot.service.rules;

import io.knowledge_copilot.data.enums.FilePermissionTypeCode;
import io.knowledge_copilot.data.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class FileRule {
    private final FileRepository fileRepository;

    public void assertExistsPermission(Long id,
                                       Collection<String> ldapGroupNameCollection,
                                       Collection<FilePermissionTypeCode> filePermissionTypeCodeCollection) {
        boolean exists =
                fileRepository.existsWithPermission(id, ldapGroupNameCollection, filePermissionTypeCodeCollection);
        if (!exists) {
            throw new AccessDeniedException("User does not have permission to this file");
        }
    }
}
