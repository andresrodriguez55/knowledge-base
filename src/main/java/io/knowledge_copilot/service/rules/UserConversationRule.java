package io.knowledge_copilot.service.rules;

import io.knowledge_copilot.data.repository.UserConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserConversationRule {
    private final UserConversationRepository userConversationRepository;

    public void assertUserHasAccessToConversation(String username, String conversationId) {
        if (!userConversationRepository.existsByUsernameAndConversationId(username, conversationId)) {
            throw new AccessDeniedException("User does not belong to this conversation");
        }
    }
}
