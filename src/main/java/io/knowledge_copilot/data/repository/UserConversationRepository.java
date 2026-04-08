package io.knowledge_copilot.data.repository;

import io.knowledge_copilot.data.entity.UserConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserConversationRepository extends JpaRepository<UserConversation, Long> {
    Page<UserConversation> findByUsernameOrderByCreatedDateDesc(String username,
                                                                Pageable pageable);

    Optional<UserConversation> findByConversationId(String conversationId);

    boolean existsByUsernameAndConversationId(String username, String conversationId);
}
