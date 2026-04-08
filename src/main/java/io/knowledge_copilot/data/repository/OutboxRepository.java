package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.Outbox;
import io.knowledge_copilot.data.enums.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxRepository extends JpaRepository<Outbox, Long> {
    List<Outbox> findTop100ByStatusOrderByCreatedDateAsc(OutboxStatus status);
}
