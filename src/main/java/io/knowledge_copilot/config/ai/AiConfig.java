package io.knowledge_copilot.config.ai;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.BatchingStrategy;
import org.springframework.ai.embedding.TokenCountBatchingStrategy;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@RequiredArgsConstructor
public class AiConfig {
    private final RerankProperties rerankProperties;

    @Bean
    public WebClient rerankWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl(rerankProperties.getBaseUrl())
                .build();
    }

    @Bean
    public TokenTextSplitter tokenTextSplitter(TokenProperties tokenProperties) {
        return TokenTextSplitter.builder()
                .withChunkSize(tokenProperties.getChunkSize())
                .withMinChunkSizeChars(tokenProperties.getMinChunkSizeChars())
                .withMinChunkLengthToEmbed(tokenProperties.getMinChunkLengthToEmbed())
                .withMaxNumChunks(tokenProperties.getMaxNumChunks())
                .withKeepSeparator(tokenProperties.isKeepSeparator())
                .build();
    }

    @Bean
    public BatchingStrategy customTokenCountBatchingStrategy(EmbeddingProperties embeddingProperties) {
        return new TokenCountBatchingStrategy(
                embeddingProperties.getEncodingType(),
                embeddingProperties.getMaxInputTokenCount(),
                embeddingProperties.getReservePercentage(),
                Document.DEFAULT_CONTENT_FORMATTER,
                embeddingProperties.getMetadataModel());
    }

    @Bean
    public ChatMemory chatMemory(QueryProperties queryProperties,
                                 JdbcChatMemoryRepository jdbcChatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .maxMessages(queryProperties.getMaxMessages())
                .chatMemoryRepository(jdbcChatMemoryRepository)
                .build();
    }

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .build();
    }

    @Bean
    public RateLimiter queryRateLimiter(RateLimiterRegistry rateLimiterRegistry,
                                        QueryProperties queryProperties) {
        return rateLimiterRegistry.rateLimiter(queryProperties.getRateLimiterPrefixName());
    }

    @Bean
    public Bulkhead queryBulkhead(BulkheadRegistry bulkheadRegistry,
                                  QueryProperties queryProperties) {
        return bulkheadRegistry.bulkhead(queryProperties.getBulkheadName());
    }
}
