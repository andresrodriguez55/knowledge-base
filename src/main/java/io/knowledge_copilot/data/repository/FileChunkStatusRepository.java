package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.FileChunkStatus;
import io.knowledge_copilot.data.enums.FileChunkStatusCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FileChunkStatusRepository extends JpaRepository<FileChunkStatus, Long> {
    Optional<FileChunkStatus> findByCode(FileChunkStatusCode code);
}
