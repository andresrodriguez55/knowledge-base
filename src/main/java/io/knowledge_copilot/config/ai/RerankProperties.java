package io.knowledge_copilot.config.ai;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "integration.rerank")
public class RerankProperties{
    private String bulkheadName = "rerank-bulkhead";
    private String circuitBreakerName = "rerank-circuit-breaker";
    private String baseUrl;
    private Integer topN;
    private Boolean returnDocuments;
    private Boolean normalize;
}