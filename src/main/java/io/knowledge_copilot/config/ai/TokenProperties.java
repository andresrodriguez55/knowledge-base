package io.knowledge_copilot.config.ai;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "token")
public class TokenProperties {
    private int chunkSize = 330;
    private int minChunkSizeChars = 70;
    private int minChunkLengthToEmbed = 10;
    private int maxNumChunks = 400;
    private boolean keepSeparator = true;
}
