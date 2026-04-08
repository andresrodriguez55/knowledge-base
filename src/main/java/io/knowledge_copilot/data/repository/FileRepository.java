package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.File;
import io.knowledge_copilot.data.enums.FilePermissionTypeCode;
import io.knowledge_copilot.data.enums.FileStatusCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface FileRepository extends
        JpaRepository<File, Long>,
        JpaSpecificationExecutor<File> {
    @Modifying
    @Query("""
            UPDATE File f
            SET f.totalChunks = :totalChunks
            WHERE f.id = :id
            """)
    void updateTotalChunks(@Param("id") Long id, @Param("totalChunks") int totalChunks);

    @Query("""
                SELECT COUNT(f) > 0
                FROM File f
                JOIN f.filePermissionList fp
                JOIN fp.ldapGroup lg
                JOIN fp.filePermissionType fpt
                WHERE f.id = :fileId
                  AND lg.name IN :groupNames
                  AND fpt.code IN :allowedCodes
            """)
    boolean existsWithPermission(
            @Param("fileId") Long fileId,
            @Param("groupNames") Collection<String> groupNames,
            @Param("allowedCodes") Collection<FilePermissionTypeCode> allowedCodes
    );

    @Query("""
            SELECT f
            FROM File f
            WHERE f.id in :idCollection
            """)
    List<File> findByIdCollection(@Param("idCollection") List<Long> idCollection);

    @Modifying
    @Query("""
                UPDATE File f
                SET f.processedChunks = f.processedChunks + 1
                WHERE f.id = :fileId
            """)
    void incrementProcessedChunkCount(@Param("fileId") Long fileId);

    @Modifying
    @Query("""
                UPDATE File f
                SET f.status = (
                    SELECT fs
                    FROM FileStatus fs
                    WHERE fs.code = :completedStatus
                )
                WHERE f.id = :fileId
                  AND f.processedChunks = f.totalChunks
            """)
    void markAsCompletedIfDone(@Param("fileId") Long fileId, @Param("completedStatus") FileStatusCode completedStatus);

    @Modifying
    @Query("""
            UPDATE File f
            SET f.status = (
                SELECT fs
                FROM FileStatus fs
                WHERE fs.code = :statusCode
            )
            WHERE f.id = :id
            """)
    void updateStatus(@Param("id") Long id, @Param("statusCode") FileStatusCode statusCode);

    @Modifying
    @Query("""
            UPDATE File f
            SET f.status = (
                SELECT fs
                FROM FileStatus fs
                WHERE fs.code = :statusCode
            )
            WHERE f.id = (
                SELECT fc.file.id
                FROM FileChunk fc
                WHERE fc.id = :fileChunkId
            )
            """)
    void updateStatusByFileChunkId(@Param("fileChunkId") Long fileChunkId,
                                   @Param("statusCode") FileStatusCode statusCode);
}
