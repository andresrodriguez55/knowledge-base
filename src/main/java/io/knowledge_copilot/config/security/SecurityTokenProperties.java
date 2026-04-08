package io.knowledge_copilot.config.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "security.token")
public class SecurityTokenProperties {
    private String key;
    private long accessTokenExpirationMinutes;
    private long refreshTokenExpirationMinutes;
}
