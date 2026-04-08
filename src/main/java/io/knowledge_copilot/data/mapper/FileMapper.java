package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.request.CreateFileRequestDto;
import io.knowledge_copilot.data.dto.response.CreateFileResponseDto;
import io.knowledge_copilot.data.dto.response.GetAllFileResponseDto;
import io.knowledge_copilot.data.dto.response.QueryFileStatusResponseDto;
import io.knowledge_copilot.data.entity.*;
import io.knowledge_copilot.data.enums.FileExtensionCode;
import io.knowledge_copilot.data.enums.FilePermissionTypeCode;
import io.knowledge_copilot.data.enums.FileStatusCode;
import io.knowledge_copilot.data.repository.FileExtensionRepository;
import io.knowledge_copilot.data.repository.FilePermissionTypeRepository;
import io.knowledge_copilot.data.repository.FileStatusRepository;
import io.knowledge_copilot.data.repository.LdapGroupRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FileMapper {
    @PersistenceContext
    private final EntityManager entityManager;
    private final LdapGroupRepository ldapGroupRepository;
    private final FileStatusRepository fileStatusRepository;
    private final FileExtensionRepository fileExtensionRepository;
    private final FilePermissionTypeRepository filePermissionTypeRepository;

    public CreateFileResponseDto toCreateDocumentResponseDto(File file) {
        return new CreateFileResponseDto(
                file.getId(),
                file.getName(),
                file.getSize(),
                Optional.ofNullable(file.getStatus())
                        .map(FileStatus::getCode)
                        .orElse(null));
    }

    //todo caches, correct mapping
    public File toFile(CreateFileRequestDto dto) {
        File file = new File();

        file.setName(dto.name());
        file.setSize(dto.size());
        file.setProcessedChunks(0);
        file.setStorageObject(entityManager.getReference(StorageObject.class, dto.storageObjectId()));

        file.setStatus(fileStatusRepository.findByCode(FileStatusCode.UPLOADED).orElseThrow());
        file.setExtension(Optional.ofNullable(StringUtils.getFilenameExtension(dto.name()))
                .flatMap(FileExtensionCode::findByCode)
                .flatMap(fileExtensionRepository::findByCode)
                .orElseThrow());

        FilePermissionType ownerPermissionType =
                filePermissionTypeRepository.findByCode(FilePermissionTypeCode.OWNER).orElseThrow();
        List<FilePermission> filePermissionList = new java.util.ArrayList<>(ldapGroupRepository.findIdsByNameIn(dto.ldapGroupNameCollection())
                .stream()
                .map(groupId -> entityManager.getReference(LdapGroup.class, groupId))
                .map(ldapGroup -> FilePermission.builder()
                        .file(file)
                        .ldapGroup(ldapGroup)
                        .filePermissionType(ownerPermissionType)
                        .isCrossDepartment(false)
                        .build())
                .toList());

        FilePermissionType readPermissionType =
                filePermissionTypeRepository.findByCode(FilePermissionTypeCode.READ).orElseThrow();
        Optional.ofNullable(dto.externalLdapGroupIdCollection())
                .orElse(Collections.emptyList())
                .stream()
                .map(groupId -> entityManager.getReference(LdapGroup.class, groupId))
                .map(ldapGroup -> FilePermission.builder()
                        .file(file)
                        .ldapGroup(ldapGroup)
                        .filePermissionType(readPermissionType)
                        .isCrossDepartment(true)
                        .build())
                .forEach(filePermissionList::add);

        file.setFilePermissionList(filePermissionList);

        List<Tag> tagList = Optional.ofNullable(dto.tagIdCollection())
                .orElse(Collections.emptyList())
                .stream()
                .map(tagId -> entityManager.getReference(Tag.class, tagId))
                .toList();
        file.setTagList(tagList);

        return file;
    }

    public GetAllFileResponseDto toGetAllFileResponseDto(File file) {
        return new GetAllFileResponseDto(
                file.getId(),
                file.getName(),
                Optional.ofNullable(file.getExtension())
                        .map(FileExtension::getCode)
                        .map(FileExtensionCode::name)
                        .orElse(null),
                file.getSize(),
                file.getTotalChunks(),
                file.getProcessedChunks(),
                Optional.ofNullable(file.getStatus())
                        .map(FileStatus::getCode)
                        .orElse(null));
    }

    public QueryFileStatusResponseDto toQueryFileStatusResponseDto(File entity) {
        return new QueryFileStatusResponseDto(
                entity.getId(),
                entity.getStatus().getCode(),
                entity.getTotalChunks(),
                entity.getProcessedChunks());
    }
}
