package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.StorageObjectProvider;
import io.knowledge_copilot.data.enums.StorageObjectProviderCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StorageObjectProviderRepository extends JpaRepository<StorageObjectProvider, Long> {
    Optional<StorageObjectProvider> findByCode(StorageObjectProviderCode code);
}
