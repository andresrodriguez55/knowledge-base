package io.knowledge_copilot.bootstrap;

import io.knowledge_copilot.service.LdapGroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(value = "ldap.synchronization", havingValue = "true", matchIfMissing = true)
public class LdapGroupSynchronizer implements ApplicationListener<ApplicationReadyEvent> {
    private final LdapGroupService ldapGroupService;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        ldapGroupService.synchronize();
    }
}
