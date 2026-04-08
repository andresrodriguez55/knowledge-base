package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.FileExtension;
import io.knowledge_copilot.data.enums.FileExtensionCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FileExtensionRepository extends JpaRepository<FileExtension, Long> {
    Optional<FileExtension> findByCode(FileExtensionCode code);
}
