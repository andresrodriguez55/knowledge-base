package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.FileChunk;
import io.knowledge_copilot.data.entity.FileChunk_;
import io.knowledge_copilot.data.enums.FileChunkStatusCode;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FileChunkRepository extends JpaRepository<FileChunk, Long> {
    @EntityGraph(attributePaths = {
            FileChunk_.FILE,

    })
    @Query("""
            SELECT fc
            FROM FileChunk fc
            WHERE fc.vectorId = :vectorId
            """)
    Optional<FileChunk> findByVectorIdWithFile(String vectorId);

    @Modifying
    @Query("""
            UPDATE FileChunk fc
            SET fc.status = (
                SELECT fcs
                FROM FileChunkStatus fcs
                WHERE fcs.code = :statusCode
            )
            WHERE fc.id = :id
            """)
    void updateStatus(@Param("id") Long id, @Param("statusCode") FileChunkStatusCode statusCode);

    @Modifying
    @Query("""
            DELETE FileChunk fc
            WHERE fc.file.id = :fileId
            """)
    void deleteByFileId(@Param("fileId") Long fileId);
}
