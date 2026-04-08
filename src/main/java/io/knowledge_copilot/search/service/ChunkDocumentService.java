package io.knowledge_copilot.search.service;

import co.elastic.clients.elasticsearch._types.FieldValue;
import io.knowledge_copilot.data.entity.FileChunk;
import io.knowledge_copilot.search.data.document.ChunkDocument;
import io.knowledge_copilot.search.data.dto.GetAllBm25ResponseDto;
import io.knowledge_copilot.search.data.mapper.ChunkDocumentMapper;
import io.knowledge_copilot.search.data.repository.ChunkDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChunkDocumentService {
    private final ChunkDocumentRepository chunkDocumentRepository;
    private final ElasticsearchOperations elasticsearchOperations;
    private final ChunkDocumentMapper chunkDocumentMapper;

    public void delete(Long fileId) {
        chunkDocumentRepository.deleteByFileId(fileId);
    }

    public void save(FileChunk fileChunk) {
        chunkDocumentRepository.save(chunkDocumentMapper.toChunkDocument(fileChunk));
    }

    public List<GetAllBm25ResponseDto> search(String query,
                                              List<String> groups,
                                              int size) {
        Query searchQuery = NativeQuery.builder()
                .withQuery(q ->
                        q.bool(b ->
                                b.must(m ->
                                                m.match(t -> t
                                                        .field(ChunkDocument.TEXT)
                                                        .query(query)))
                                        .filter(f -> f
                                                .terms(t -> t
                                                        .field("%s.%s".formatted(
                                                                ChunkDocument.LDAP_GROUPS,
                                                                ChunkDocument.KEYWORD))
                                                        .terms(v -> v.value(groups
                                                                .stream()
                                                                .map(FieldValue::of)
                                                                .toList()))))))
                .withMaxResults(size)
                .build();

        return elasticsearchOperations.search(searchQuery, ChunkDocument.class)
                .stream()
                .map(chunkDocumentMapper::toGetAllBm25ResponseDto)
                .toList();
    }
}