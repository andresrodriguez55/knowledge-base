package io.knowledge_copilot.service.filters.query.enrichment.steps;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@ConditionalOnProperty(
        prefix = "rag.pipeline.query-enrichment",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
@Order(1)
@Component
public class RewriteQueryEnrichment implements QueryEnrichment {
    private final RewriteQueryTransformer rewriteQueryTransformer;

    public RewriteQueryEnrichment(ChatClient.Builder chatClientBuilder) {
        rewriteQueryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(chatClientBuilder)
                .targetSearchSystem("vector system and search engine")
                .promptTemplate(new PromptTemplate("""
                        Given a user query, rewrite it to provide better results when
                        querying to a {target}, this target does not have a direct relation with the query. 
                        Remove any irrelevant information,
                        and ensure the query is concise and specific.
                        
                        Original query:
                        {query}
                        
                        Rewritten query:
                        """))
                .build();
    }

    @Override
    public Document enrich(Document document) {
        Query rewritten = rewriteQueryTransformer.transform(new Query(document.getText()));
        return new Document(rewritten.text(), document.getMetadata());
    }
}
