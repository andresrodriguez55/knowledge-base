package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.request.CreateFileChunkRequestDto;
import io.knowledge_copilot.data.dto.response.CreateFileChunkResponseDto;
import io.knowledge_copilot.data.dto.response.GetFileChunkResponseDto;
import io.knowledge_copilot.data.entity.File;
import io.knowledge_copilot.data.entity.FileChunk;
import io.knowledge_copilot.data.entity.FileChunkStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FileChunkMapper {
    @PersistenceContext
    private EntityManager entityManager;

    public CreateFileChunkRequestDto toCreateFileChunkRequestDto(Long fileId,
                                                                 Document document,
                                                                 String vectorId) {
        return new CreateFileChunkRequestDto(
                fileId,
                document.getText(),
                vectorId);
    }

    public FileChunk toFileChunk(CreateFileChunkRequestDto dto,
                                 FileChunkStatus fileChunkStatus) {
        FileChunk entity = new FileChunk();
        entity.setFile(entityManager.getReference(File.class, dto.fileId()));
        entity.setVectorId(dto.vectorId());
        entity.setContent(dto.content());
        entity.setStatus(fileChunkStatus);
        return entity;
    }

    public CreateFileChunkResponseDto toCreateFileChunkResponseDto(FileChunk entity) {
        return new CreateFileChunkResponseDto(
                entity.getId(),
                entity.getFile().getId(),
                entity.getVectorId(),
                entity.getStatus().getCode());
    }

    public GetFileChunkResponseDto toGetFileChunkResponseDto(FileChunk entity) {
        return new GetFileChunkResponseDto(
                entity.getId(),
                entity.getFile().getName(),
                entity.getContent(),
                entity.getFile().getId());
    }
}
