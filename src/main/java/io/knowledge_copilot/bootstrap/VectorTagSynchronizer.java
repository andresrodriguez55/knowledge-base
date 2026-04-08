package io.knowledge_copilot.bootstrap;

import io.knowledge_copilot.data.dto.enums.VectorType;
import io.knowledge_copilot.data.dto.request.CreateTagVectorRequestDto;
import io.knowledge_copilot.data.repository.TagRepository;
import io.knowledge_copilot.data.repository.specification.VectorExpressionFilterBuilder;
import io.knowledge_copilot.service.VectorService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(value = "vector-tag.synchronization", havingValue = "true", matchIfMissing = true)
public class VectorTagSynchronizer implements ApplicationListener<ApplicationReadyEvent> {
    private final VectorService vectorService;
    private final VectorStore vectorStore;
    private final TagRepository tagRepository;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        vectorStore.delete(new VectorExpressionFilterBuilder()
                .type(VectorType.TAG)
                .build());
        tagRepository.findAll()
                .forEach(tag -> {
                    vectorService.saveTag(new CreateTagVectorRequestDto(tag.getName(), tag.getName()));
                });
    }
}
