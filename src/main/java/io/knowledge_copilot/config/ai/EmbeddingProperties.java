package io.knowledge_copilot.config.ai;

import com.knuddels.jtokkit.api.EncodingType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.ai.document.MetadataMode;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "embedding")
public class EmbeddingProperties {
    private EncodingType encodingType = EncodingType.CL100K_BASE;
    private int maxInputTokenCount = 1000;
    private double reservePercentage = 0.1D;
    private MetadataMode metadataModel = MetadataMode.NONE;
}
