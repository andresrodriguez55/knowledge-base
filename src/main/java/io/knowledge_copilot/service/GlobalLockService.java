package io.knowledge_copilot.service;

import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.integration.support.locks.LockRegistry;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.concurrent.locks.Lock;

@Validated
@Component
@RequiredArgsConstructor
public class GlobalLockService {
    private final LockRegistry lockRegistry;

    @Transactional
    public void executeTransactionalWithLock(@NotEmpty String key, Runnable task) {
        Lock lock = lockRegistry.obtain(key);
        lock.lock();
        try {
            task.run();
        } finally {
            lock.unlock();
        }
    }
}
