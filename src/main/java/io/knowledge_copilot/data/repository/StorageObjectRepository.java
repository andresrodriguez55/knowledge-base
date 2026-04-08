package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.StorageObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StorageObjectRepository extends JpaRepository<StorageObject, Long> {
}
