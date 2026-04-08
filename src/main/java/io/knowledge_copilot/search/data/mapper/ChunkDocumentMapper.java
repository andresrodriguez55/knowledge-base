package io.knowledge_copilot.search.data.mapper;

import io.knowledge_copilot.data.entity.FileChunk;
import io.knowledge_copilot.data.repository.LdapGroupRepository;
import io.knowledge_copilot.search.data.document.ChunkDocument;
import io.knowledge_copilot.search.data.dto.GetAllBm25ResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChunkDocumentMapper {
    private final LdapGroupRepository ldapGroupRepository;

    public ChunkDocument toChunkDocument(FileChunk entity) {
        return new ChunkDocument(
                entity.getId(),
                entity.getFile().getId(),
                entity.getFile().getName(),
                entity.getContent(),
                ldapGroupRepository.findNamesByFileChunkId(entity.getId()));
    }

    public GetAllBm25ResponseDto toGetAllBm25ResponseDto(SearchHit searchHit) {
        ChunkDocument chunkDocument = (ChunkDocument) searchHit.getContent();
        return new GetAllBm25ResponseDto(
                chunkDocument.getId(),
                chunkDocument.getFileName(),
                chunkDocument.getText(),
                searchHit.getScore());
    }
}
