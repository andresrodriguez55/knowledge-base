package io.knowledge_copilot.service.resilience;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

import static io.knowledge_copilot.data.constant.Resilience.SEPARATOR;

@Service
@RequiredArgsConstructor
public class BulkheadService {
    private final BulkheadRegistry registry;

    public <T> T callWithBulkhead(Supplier<T> supplier, String... names) throws BulkheadFullException {
        Bulkhead bulkhead = getBulkhead(names);
        bulkhead.acquirePermission();
        try {
            return supplier.get();
        } finally {
            bulkhead.releasePermission();
        }
    }

    public Bulkhead getBulkhead(String... names) {
        String name = String.join(SEPARATOR, names);
        return registry.bulkhead(name);
    }
}
