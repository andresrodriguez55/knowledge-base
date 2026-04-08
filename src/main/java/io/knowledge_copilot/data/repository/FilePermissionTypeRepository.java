package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.FilePermissionType;
import io.knowledge_copilot.data.enums.FilePermissionTypeCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FilePermissionTypeRepository extends JpaRepository<FilePermissionType, Long> {
    Optional<FilePermissionType> findByCode(FilePermissionTypeCode code);
}
