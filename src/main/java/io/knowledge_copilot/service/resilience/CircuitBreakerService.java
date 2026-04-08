package io.knowledge_copilot.service.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static io.knowledge_copilot.data.constant.Resilience.SEPARATOR;

@Service
@RequiredArgsConstructor
public class CircuitBreakerService {
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public CircuitBreaker getCircuitBreaker(String... names) {
        String name = String.join(SEPARATOR, names);
        return circuitBreakerRegistry.circuitBreaker(name);
    }
}
