package io.knowledge_copilot.service.resilience;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static io.knowledge_copilot.data.constant.Resilience.SEPARATOR;

@Component
@RequiredArgsConstructor
public class RateLimiterService {
    private final RateLimiterRegistry rateLimiterRegistry;

    public RateLimiter getRateLimiter(String... names) {
        String name = String.join(SEPARATOR, names);
        return rateLimiterRegistry.rateLimiter(name);
    }
}
