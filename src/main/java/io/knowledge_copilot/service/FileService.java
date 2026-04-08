package io.knowledge_copilot.service;

import io.knowledge_copilot.data.dto.request.*;
import io.knowledge_copilot.data.dto.response.*;
import io.knowledge_copilot.data.entity.File;
import io.knowledge_copilot.data.enums.FilePermissionTypeCode;
import io.knowledge_copilot.data.enums.OutboxMessageType;
import io.knowledge_copilot.data.enums.StorageObjectProviderCode;
import io.knowledge_copilot.data.event.FileUploadedOutboxEvent;
import io.knowledge_copilot.data.event.OutboxEvent;
import io.knowledge_copilot.data.mapper.FileMapper;
import io.knowledge_copilot.data.repository.FileRepository;
import io.knowledge_copilot.data.repository.LdapGroupRepository;
import io.knowledge_copilot.data.repository.specification.FileSpecification;
import io.knowledge_copilot.search.service.ChunkDocumentService;
import io.knowledge_copilot.security.context.ContextHolder;
import io.knowledge_copilot.service.rules.FileRule;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Validated
@Service
@RequiredArgsConstructor
public class FileService {
    private final FileMapper fileMapper;
    private final FileRepository fileRepository;
    private final OutboxService outboxService;
    private final StorageObjectService storageObjectService;
    private final FileRule fileRule;
    private final VectorService vectorService;
    private final FileChunkService fileChunkService;
    private final ChunkDocumentService documentService;
    private final LdapGroupRepository ldapGroupRepository;

    //todo permission
    public List<QueryFileStatusResponseDto>
    getStatuses(@Valid @NotNull QueryFileStatusRequestDto dto) {
        return fileRepository.findByIdCollection(dto.idList())
                .stream()
                .map(fileMapper::toQueryFileStatusResponseDto)
                .toList();
    }

    //todo filter by permission
    public Page<GetAllFileResponseDto> findAll(@NotNull Pageable pageable,
                                               @NotNull GetAllFileRequestDto getAllFileRequestDto,
                                               @NotNull Collection<String> ldapGroupNameCollection) {
        if (ldapGroupNameCollection.isEmpty()) {
            return Page.empty();
        }

        return fileRepository.findAll(
                        FileSpecification.filterBy(
                                getAllFileRequestDto.name(),
                                getAllFileRequestDto.extension(),
                                ldapGroupNameCollection),
                        pageable)
                .map(fileMapper::toGetAllFileResponseDto);
    }

    @Transactional
    public CreateFileResponseDto upload(@NotNull MultipartFile multipartFile,
                                        UploadMetadataRequestDto uploadMetadataRequestDto) throws IOException {
        UploadStorageObjectResponseDto uploadStorageObjectResponseDto =
                storageObjectService.upload(
                        new UploadStorageObjectRequestDto(
                                storageObjectService.generateUniqueObjectName(multipartFile.getOriginalFilename()),
                                multipartFile.getContentType(),
                                multipartFile.getInputStream(),
                                multipartFile.getSize(),
                                StorageObjectService.DEFAULT_BUCKET_NAME),
                        StorageObjectProviderCode.SEAWEEDFS);

        CreateFileRequestDto createFileRequestDto =
                new CreateFileRequestDto(
                        multipartFile.getOriginalFilename(),
                        multipartFile.getSize(),
                        uploadStorageObjectResponseDto.id(),
                        ContextHolder.getContext().getLdapGroupNameSet(),
                        uploadMetadataRequestDto.tagIdSet(),
                        uploadMetadataRequestDto.externalLdapGroupIdSet());
        CreateFileResponseDto createFileResponseDto = save(createFileRequestDto);

        Set<String> ldapGroupNameSet = new HashSet<>(ContextHolder.getContext().getLdapGroupNameSet());
        if (!CollectionUtils.isEmpty(uploadMetadataRequestDto.externalLdapGroupIdSet())) {
            ldapGroupNameSet.addAll(ldapGroupRepository
                    .findNamesByIdCollection(uploadMetadataRequestDto.externalLdapGroupIdSet()));
        }

        OutboxEvent outboxEvent = new FileUploadedOutboxEvent(
                createFileResponseDto.id(),
                createFileResponseDto.name(),
                uploadStorageObjectResponseDto.id(),
                ldapGroupNameSet,
                Optional.ofNullable(uploadMetadataRequestDto.tagIdSet())
                        .orElse(Collections.emptySet()));
        outboxService.save(
                new CreateOutboxRequestDto(
                        createFileResponseDto.id(),
                        OutboxMessageType.DOCUMENT_UPLOADED,
                        outboxEvent));

        return createFileResponseDto;
    }

    private CreateFileResponseDto save(@Valid @NotNull CreateFileRequestDto documentRequestDto) {
        return fileMapper.toCreateDocumentResponseDto(fileRepository.save(fileMapper.toFile(documentRequestDto)));
    }

    @Transactional
    public void delete(@NotNull Long id) {
        fileRule.assertExistsPermission(
                id,
                ContextHolder.getContext().getLdapGroupNameSet(),
                List.of(FilePermissionTypeCode.WRITE, FilePermissionTypeCode.OWNER));
        fileRepository.findById(id)
                .ifPresent(file -> {
                    documentService.delete(id);
                    vectorService.deleteByFileId(id);
                    fileChunkService.deleteByFileId(id);
                    fileRepository.delete(file);
                    storageObjectService.delete(file.getStorageObject().getId());
                });
    }

    public DownloadFileResponseDto download(@NotNull Long fileId) {
        File file = fileRepository.findById(fileId).orElseThrow();
        fileRule.assertExistsPermission(
                fileId,
                ContextHolder.getContext().getLdapGroupNameSet(),
                List.of(FilePermissionTypeCode.READ, FilePermissionTypeCode.WRITE, FilePermissionTypeCode.OWNER));
        InputStreamResource inputStreamResource = new InputStreamResource(
                storageObjectService.downloadStream(
                        file.getStorageObject().getId()));
        return new DownloadFileResponseDto(file.getName(), file.getSize(), inputStreamResource);
    }
}
