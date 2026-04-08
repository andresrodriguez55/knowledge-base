package io.knowledge_copilot.security.context;

import lombok.Getter;
import lombok.Setter;

import java.util.Collections;
import java.util.Set;

@Getter
@Setter
public class UserContext {
    private static final String SYSTEM = "SYSTEM";

    private String username;
    private Set<String> ldapGroupNameSet;

    public UserContext() {
        username = SYSTEM;
        ldapGroupNameSet = Collections.emptySet();
    }
}
