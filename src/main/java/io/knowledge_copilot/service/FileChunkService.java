package io.knowledge_copilot.service;

import io.knowledge_copilot.data.dto.request.CreateChunkVectorRequestDto;
import io.knowledge_copilot.data.dto.request.CreateFileChunkRequestDto;
import io.knowledge_copilot.data.dto.request.CreateOutboxRequestDto;
import io.knowledge_copilot.data.dto.request.GetAllVectorTagRequestDto;
import io.knowledge_copilot.data.dto.response.CreateFileChunkResponseDto;
import io.knowledge_copilot.data.dto.response.GetAllVectorTagResponseDto;
import io.knowledge_copilot.data.dto.response.GetFileChunkResponseDto;
import io.knowledge_copilot.data.entity.FileChunk;
import io.knowledge_copilot.data.entity.FileChunkStatus;
import io.knowledge_copilot.data.enums.FileChunkStatusCode;
import io.knowledge_copilot.data.enums.FileStatusCode;
import io.knowledge_copilot.data.enums.OutboxMessageType;
import io.knowledge_copilot.data.event.FileChunkCreatedOutboxEvent;
import io.knowledge_copilot.data.event.OutboxEvent;
import io.knowledge_copilot.data.mapper.FileChunkMapper;
import io.knowledge_copilot.data.repository.FileChunkRepository;
import io.knowledge_copilot.data.repository.FileChunkStatusRepository;
import io.knowledge_copilot.data.repository.FileRepository;
import io.knowledge_copilot.data.repository.TagRepository;
import io.knowledge_copilot.search.service.ChunkDocumentService;
import io.knowledge_copilot.service.exception.BusinessException;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Validated
@Service
@RequiredArgsConstructor
public class FileChunkService {
    private final FileRepository fileRepository;
    private final FileChunkStatusRepository fileChunkStatusRepository;
    private final FileChunkRepository fileChunkRepository;
    private final OutboxService outboxService;
    private final TokenTextSplitter tokenTextSplitter;
    private final FileChunkMapper fileChunkMapper;
    private final StorageObjectService storageObjectService;
    private final VectorService vectorService;
    private final TagRepository tagRepository;
    private final ChunkDocumentService chunkDocumentService;

    //todo summary ?
    //todo optimize by pages - streaming
    //todo strategy by extension - tika - md
    //todo streaming option
    @Transactional
    public void chunk(@NotNull Long fileId,
                      @NotEmpty String fileName,
                      @NotNull Long storageObjectId,
                      @NotNull Set<String> ldapGroupNameSet,
                      @NotNull Set<Long> tagIdSet) {
        if (!fileRepository.existsById(fileId)) {
            return;
        }

        fileRepository.updateStatus(fileId, FileStatusCode.PROCESSING);
        try (InputStream inputStream = storageObjectService.downloadStream(storageObjectId)) {
            List<Document> documentChunkList = chunk(inputStream);
            fileRepository.updateTotalChunks(fileId, documentChunkList.size());

            List<CreateFileChunkRequestDto> createFileChunkRequestDtoList = documentChunkList.stream()
                    .map(documentChunk -> fileChunkMapper.toCreateFileChunkRequestDto(
                            fileId,
                            documentChunk,
                            vectorService.produceUniqueIdentifier()))
                    .toList();
            List<CreateFileChunkResponseDto> createFileChunkResponseDtoList =
                    save(createFileChunkRequestDtoList, FileChunkStatusCode.PENDING);

            Set<String> tagNameSet = tagRepository.findNamesInIdCollection(tagIdSet);

            List<CreateOutboxRequestDto> createOutboxRequestDtoList = new LinkedList<>();
            for (int i = 0; i < createFileChunkResponseDtoList.size(); i++) {
                Document documentChunk = documentChunkList.get(i);
                CreateFileChunkResponseDto createFileChunkResponseDto = createFileChunkResponseDtoList.get(i);

                OutboxEvent outboxEvent = new FileChunkCreatedOutboxEvent(
                        createFileChunkResponseDto.fileId(),
                        fileName,
                        createFileChunkResponseDto.id(),
                        createFileChunkResponseDto.vectorId(),
                        ldapGroupNameSet,
                        tagNameSet,
                        documentChunk.getText(),
                        documentChunk.getMetadata());
                CreateOutboxRequestDto createOutboxRequestDto =
                        new CreateOutboxRequestDto(
                                createFileChunkResponseDto.id(),
                                OutboxMessageType.DOCUMENT_CHUNK_CREATED,
                                outboxEvent);
                createOutboxRequestDtoList.addLast(createOutboxRequestDto);
            }
            outboxService.save(createOutboxRequestDtoList);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private List<Document> chunk(@NotNull InputStream inputStream) {
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(new InputStreamResource(inputStream));
        List<Document> documentList = tikaDocumentReader.read();
        Document document = documentList.getFirst();
        return tokenTextSplitter.split(document);
    }

    //todo idempotency
    @Transactional
    public void processChunk(@NotNull Long fileId,
                             @NotEmpty String fileName,
                             @NotNull Long fileChunkId,
                             @NotEmpty String vectorId,
                             @NotNull Set<String> ldapGroupNameSet,
                             @NotNull Set<String> tagNameSet,
                             @NotEmpty String text,
                             @NotNull Map<String, Object> metadata) {
        if (!fileRepository.existsById(fileId) || !fileChunkRepository.existsById(fileChunkId)) {
            return;
        }

        Document document = new Document(text, metadata);

        //todo
        Set<String> augmentedTagNameSet = new HashSet<>(tagNameSet);
        Set<String> similarTagNameSet = vectorService.findAllTag( //todo
                        new GetAllVectorTagRequestDto(text, 10, 0.3d))
                .stream()
                .map(GetAllVectorTagResponseDto::id)
                .collect(Collectors.toSet());
        augmentedTagNameSet.addAll(similarTagNameSet);

        vectorService.saveChunk(
                new CreateChunkVectorRequestDto(
                        vectorId,
                        fileId,
                        fileName,
                        ldapGroupNameSet,
                        augmentedTagNameSet,
                        document.getText()));

        fileChunkRepository.findById(fileChunkId)
                .ifPresent(chunkDocumentService::save);
        fileChunkRepository.updateStatus(fileChunkId, FileChunkStatusCode.PROCESSED);
        fileRepository.incrementProcessedChunkCount(fileId);
        fileRepository.markAsCompletedIfDone(fileId, FileStatusCode.COMPLETED);
    }

    private List<CreateFileChunkResponseDto> save(@NotEmpty List<CreateFileChunkRequestDto> dtoList,
                                                 @NotNull FileChunkStatusCode statusCode) {
        FileChunkStatus fileChunkStatus = fileChunkStatusRepository.findByCode(statusCode)
                .orElseThrow();
        List<FileChunk> fileChunkList = dtoList.stream()
                .map(dto -> fileChunkMapper.toFileChunk(dto, fileChunkStatus))
                .toList();
        return fileChunkRepository.saveAll(fileChunkList)
                .stream()
                .map(fileChunkMapper::toCreateFileChunkResponseDto)
                .toList();
    }

    //todo permission control
    public GetFileChunkResponseDto getById(@NotNull Long id) {
        FileChunk fileChunk = fileChunkRepository.findById(id)
                .orElseThrow(() -> new BusinessException("file chunk not found"));
        return fileChunkMapper.toGetFileChunkResponseDto(fileChunk);
    }

    //todo permission control
    public void deleteByFileId(@NotNull Long fileId) {
        fileChunkRepository.deleteByFileId(fileId);
    }
}
