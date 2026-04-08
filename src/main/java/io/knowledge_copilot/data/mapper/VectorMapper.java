package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.enums.StreamChunkType;
import io.knowledge_copilot.data.dto.enums.VectorType;
import io.knowledge_copilot.data.dto.request.CreateChunkVectorRequestDto;
import io.knowledge_copilot.data.dto.request.CreateTagVectorRequestDto;
import io.knowledge_copilot.data.dto.request.GetAllVectorChunkRequestDto;
import io.knowledge_copilot.data.dto.request.GetAllVectorTagRequestDto;
import io.knowledge_copilot.data.dto.response.*;
import io.knowledge_copilot.data.entity.File;
import io.knowledge_copilot.data.entity.FileChunk;
import io.knowledge_copilot.data.repository.FileChunkRepository;
import io.knowledge_copilot.data.repository.specification.VectorExpressionFilterBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static io.knowledge_copilot.data.constant.VectorMetadataAttribute.*;

@Component
@RequiredArgsConstructor
public class VectorMapper {
    private final static String CONTEXT_TEXT_SEPARATOR = "\n\n---\n\n";
    private final static String CONTEXT_SYSTEM_PROMPT = "Answer the user using only the following context:\n";

    private final FileChunkRepository fileChunkRepository;

    public CreateVectorResponseDto toCreateVectorResponseDto(Document document) {
        return new CreateVectorResponseDto(document.getId());
    }

    public Document toDocument(CreateTagVectorRequestDto dto) {
        Map<String, Object> metadata = Map.of(TYPE, VectorType.TAG.name());
        return new Document(dto.id(), dto.content(), metadata);
    }

    public Document toDocument(CreateChunkVectorRequestDto dto) {
        Map<String, Object> metadata = new HashMap<>(
                Map.of(DOCUMENT_ID, dto.fileId(),
                        DOCUMENT_NAME, dto.filename(),
                        GROUPS, dto.ldapGroupNameSet(),
                        TYPE, VectorType.CHUNK.name()));
        if (!CollectionUtils.isEmpty(dto.tagNameSet())) {
            metadata.put(TAGS, dto.tagNameSet());
        }
        return new Document(dto.vectorId(), dto.content(), metadata);
    }

    public SearchRequest toSearchRequest(GetAllVectorTagRequestDto dto) {
        return SearchRequest
                .builder()
                .query(dto.query())
                .topK(dto.topK())
                .similarityThreshold(dto.threshold())
                .filterExpression(
                        new VectorExpressionFilterBuilder()
                                .type(VectorType.TAG)
                                .build())
                .build();
    }

    public SearchRequest toSearchRequest(GetAllVectorChunkRequestDto dto) {
        return SearchRequest
                .builder()
                .query(dto.query())
                .topK(dto.topK())
                .similarityThreshold(dto.threshold())
                .filterExpression(
                        new VectorExpressionFilterBuilder()
                                .type(VectorType.CHUNK)
                                .groups(dto.ldapGroupNameCollection())
                                .tags(dto.tagNameCollection())
                                .keywords(dto.keywordCollection())
                                .build())
                .build();
    }

    public GetAllVectorTagResponseDto toGetAllVectorTagResponseDto(Document document) {
        return new GetAllVectorTagResponseDto(
                document.getId(),
                document.getText(),
                document.getScore());
    }

    public GetAllVectorChunkResponseDto toGetAllVectorChunkResponseDto(Document document) {
        Optional<FileChunk> fileChunkOptional = fileChunkRepository.findByVectorIdWithFile(document.getId());
        return new GetAllVectorChunkResponseDto(
                document.getId(),
                document.getText(),
                document.getScore(),
                fileChunkOptional.map(FileChunk::getId).orElse(null),
                fileChunkOptional.map(FileChunk::getFile).map(File::getName).orElse(null));
    }

    public StreamChunkResponseDto toStreamChunkResponseDto(GetAllVectorChunkResponseDto dto) {
        return new StreamChunkResponseDto(
                StreamChunkType.CITATION,
                new StreamChunkResponseCitationDto(
                        dto.filename(),
                        dto.fileChunkId(),
                        dto.score(),
                        null,
                        null));
    }

    public <T> String toContextSystemPrompt(List<T> list, Function<T, String> contentExtractor) {
        String contextText = toContextText(list, contentExtractor);
        return CONTEXT_SYSTEM_PROMPT + contextText;
    }

    public <T> String toContextText(List<T> dtoList, Function<T, String> converter) {
        return dtoList.stream()
                .map(converter)
                .collect(Collectors.joining(CONTEXT_TEXT_SEPARATOR));
    }
}
