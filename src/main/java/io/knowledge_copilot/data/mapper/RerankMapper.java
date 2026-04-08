package io.knowledge_copilot.data.mapper;

import io.knowledge_copilot.data.dto.request.RerankDocumentDto;
import io.knowledge_copilot.data.dto.response.GetAllVectorChunkResponseDto;
import io.knowledge_copilot.search.data.dto.GetAllBm25ResponseDto;
import org.flywaydb.core.internal.util.CollectionsUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;

@Component
public class RerankMapper {
    public RerankDocumentDto toRerankDocumentDto(GetAllBm25ResponseDto dto) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("fileChunkId", dto.fileChunkId());
        metadata.put("filename", dto.filename());
        metadata.put("bm25Score", dto.score());
        return new RerankDocumentDto(
                String.valueOf(dto.fileChunkId()),
                dto.text(),
                metadata);
    }

    public RerankDocumentDto toRerankDocumentDto(GetAllVectorChunkResponseDto chunk) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("fileChunkId", chunk.fileChunkId());
        metadata.put("filename", chunk.filename());
        metadata.put("vectorScore", chunk.score());
        metadata.put("vectorId", chunk.id());

        return new RerankDocumentDto(String.valueOf(chunk.fileChunkId()), chunk.text(), metadata);
    }

    public <T> Collection<RerankDocumentDto> map(List<T> list, Function<T, RerankDocumentDto> mapper) {
        if (!CollectionsUtils.hasItems(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(mapper).toList();
    }
}
