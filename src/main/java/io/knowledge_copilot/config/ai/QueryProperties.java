package io.knowledge_copilot.config.ai;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "query")
public class QueryProperties {
    private int topK = 5;
    private double threshold = 0.01;
    private int maxMessages = 5;
    private int topKTags = 5;
    private double thresholdTags = 0.2;
    private String rateLimiterPrefixName = "query-rate-limiter";
    private String bulkheadName = "query-bulkhead";
}
