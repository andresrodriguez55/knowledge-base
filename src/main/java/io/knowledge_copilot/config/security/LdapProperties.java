package io.knowledge_copilot.config.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "ldap")
public class LdapProperties {
    private String url;
    private String userSearchFilter;
    private String userDnPattern;
    private String groupMembershipBase;
    private String groupMembershipFilter;
    private String groupNameAttribute;
    private String groupSearchFilter;
}
