package io.knowledge_copilot.service.advisors;

import io.knowledge_copilot.config.ai.QueryProperties;
import io.knowledge_copilot.data.dto.enums.VectorType;
import io.knowledge_copilot.data.repository.specification.VectorExpressionFilterBuilder;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;

@Validated
@Component
@RequiredArgsConstructor
public class AdvisorFactory {
    private final QueryProperties queryProperties;
    private final VectorStore vectorStore;
    private final ChatMemory chatMemory;

    public QuestionAnswerAdvisor
    createQuestionAnswerAdvisor(@NotNull Collection<String> ldapNameGroupCollection) {
        return QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .topK(queryProperties.getTopK())
                        .similarityThreshold(queryProperties.getThreshold())
                        .filterExpression(new VectorExpressionFilterBuilder()
                                .type(VectorType.CHUNK)
                                .groups(ldapNameGroupCollection)
                                .build())
                        .build())
                .build();
    }

    //todo custom advisor only for save
    public Advisor createChatMemoryAdvisor(@NotEmpty String conversationId) {
        return MessageChatMemoryAdvisor.builder(chatMemory)
                .conversationId(conversationId)
                .build();
    }
}
