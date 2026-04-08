package io.knowledge_copilot.search.data.repository;

import io.knowledge_copilot.search.data.document.ChunkDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChunkDocumentRepository extends ElasticsearchRepository<ChunkDocument, String> {
    void deleteByFileId(Long fileId);

}