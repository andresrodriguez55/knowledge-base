package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.FileStatus;
import io.knowledge_copilot.data.enums.FileStatusCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FileStatusRepository extends JpaRepository<FileStatus, Long> {
    Optional<FileStatus> findByCode(FileStatusCode code);
}
