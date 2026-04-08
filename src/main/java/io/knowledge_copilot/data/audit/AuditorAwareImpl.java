package io.knowledge_copilot.data.audit;

import io.knowledge_copilot.security.context.ContextHolder;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String> {
    @Override
    public Optional<String> getCurrentAuditor() {
        return Optional.of(ContextHolder.getContext().getUsername());
    }
}
