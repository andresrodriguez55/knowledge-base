package io.knowledge_copilot.service;

import io.knowledge_copilot.data.dto.request.CreateChunkVectorRequestDto;
import io.knowledge_copilot.data.dto.request.CreateTagVectorRequestDto;
import io.knowledge_copilot.data.dto.request.GetAllVectorChunkRequestDto;
import io.knowledge_copilot.data.dto.request.GetAllVectorTagRequestDto;
import io.knowledge_copilot.data.dto.response.CreateVectorResponseDto;
import io.knowledge_copilot.data.dto.response.GetAllVectorChunkResponseDto;
import io.knowledge_copilot.data.dto.response.GetAllVectorTagResponseDto;
import io.knowledge_copilot.data.mapper.VectorMapper;
import io.knowledge_copilot.service.filters.chunk.ChunkEnrichmentProcessor;
import io.knowledge_copilot.service.resilience.BulkheadService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

import static io.knowledge_copilot.data.constant.VectorMetadataAttribute.DOCUMENT_ID;

@Validated
@Service
@RequiredArgsConstructor
public class VectorService {
    private static final String EMBEDDING = "embedding";
    private static final String SAVE = "save";

    private final VectorMapper vectorMapper;
    private final VectorStore vectorStore;
    private final BulkheadService bulkheadService;
    private final ChunkEnrichmentProcessor chunkEnrichmentProcessor;

    public CreateVectorResponseDto saveTag(@Valid @NotNull CreateTagVectorRequestDto dto) {
        return bulkheadService.callWithBulkhead(() -> {
            Document document = vectorMapper.toDocument(dto);
            vectorStore.add(List.of(document));
            return vectorMapper.toCreateVectorResponseDto(document);
        }, EMBEDDING, SAVE);
    }

    public CreateVectorResponseDto saveChunk(@Valid @NotNull CreateChunkVectorRequestDto dto) {
        return bulkheadService.callWithBulkhead(() -> {
            Document document = vectorMapper.toDocument(dto);
            document = chunkEnrichmentProcessor.enrich(document);
            vectorStore.add(List.of(document));
            return vectorMapper.toCreateVectorResponseDto(document);
        }, EMBEDDING, SAVE);
    }

    public List<GetAllVectorTagResponseDto> findAllTag(@Valid GetAllVectorTagRequestDto dto) {
        return vectorStore.similaritySearch(vectorMapper.toSearchRequest(dto))
                .stream()
                .map(vectorMapper::toGetAllVectorTagResponseDto)
                .toList();
    }

    public List<GetAllVectorChunkResponseDto> findAllChunk(@Valid GetAllVectorChunkRequestDto dto) {
        return vectorStore.similaritySearch(vectorMapper.toSearchRequest(dto))
                .stream()
                .map(vectorMapper::toGetAllVectorChunkResponseDto)
                .toList();
    }

    public void deleteByFileId(@NotNull Long fileId) {
        FilterExpressionBuilder filterExpressionBuilder = new FilterExpressionBuilder();
        Filter.Expression expression = filterExpressionBuilder.eq(DOCUMENT_ID, fileId).build();
        vectorStore.delete(expression);
    }

    public String produceUniqueIdentifier() {
        return String.valueOf(UUID.randomUUID());
    }
}
