package io.knowledge_copilot.service.filters.query.context.explanaible;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemInsightsMetadata {
    private boolean partialAnswer;
    private boolean conflictingSources;
    private boolean fallbackUsed;
    private String fallbackReason;

    @Builder.Default
    private List<String> warnings = new ArrayList<>();
}
