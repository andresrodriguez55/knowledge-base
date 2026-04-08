package io.knowledge_copilot.service.filters.chunk;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.ai.model.transformer.KeywordMetadataEnricher.EXCERPT_KEYWORDS_METADATA_KEY;

@Order(1)
@Component
@ConditionalOnProperty(
        prefix = "rag.pipeline.keyword-extraction",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
@RequiredArgsConstructor
public class KeywordEnricher implements ChunkEnrichment {
    private final ChatModel chatModel;

    @Override
    public Document enrich(Document document) {
        KeywordMetadataEnricher keywordMetadataEnricher =
                KeywordMetadataEnricher
                        .builder(chatModel)
                        .keywordCount(10)
                        .keywordsTemplate(new PromptTemplate("""
                                    Extract %s keywords from the following text.
                                
                                    RULES:
                                    - Return ONLY comma-separated keywords
                                    - No prefix, no explanation
                                    - Use lowercase
                                    - Max 2-3 words per keyword
                                
                                    Text:
                                    {context_str}
                                """))
                        .build();
        document = keywordMetadataEnricher.apply(List.of(document)).getFirst();

        String keywords = String.valueOf(document.getMetadata()
                .get(EXCERPT_KEYWORDS_METADATA_KEY));
        List<String> keywordList = Arrays.stream(keywords.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(k -> !k.isBlank())
                .collect(Collectors.toList());

        document.getMetadata().put(EXCERPT_KEYWORDS_METADATA_KEY, keywordList);
        return document;
    }
}
