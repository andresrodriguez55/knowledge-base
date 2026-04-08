package io.knowledge_copilot.service.filters.query.context.explanaible;

import io.knowledge_copilot.service.filters.query.context.*;
import io.knowledge_copilot.service.filters.query.context.retrieved.RetrievedChunkMetadata;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class ExplainableMetadataFactory {
    public ExplainableQueryMetadata build(QueryContext queryContext) {
        List<RetrievedChunkMetadata> chunks = queryContext.getRetrievedChunkMap()
                .values()
                .stream()
                .sorted(Comparator.comparing(
                        RetrievedChunkMetadata::getFinalScore,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        int selectedCount = (int) chunks.stream()
                .filter(RetrievedChunkMetadata::isSelectedForAnswer)
                .count();

        int bm25Hits = (int) chunks.stream().filter(RetrievedChunkMetadata::isRetrievedByBm25).count();
        int vectorHits = (int) chunks.stream().filter(RetrievedChunkMetadata::isRetrievedByVector).count();
        int rerankedHits = (int) chunks.stream().filter(RetrievedChunkMetadata::isReranked).count();

        double averageSelectedScore = chunks.stream()
                .filter(RetrievedChunkMetadata::isSelectedForAnswer)
                .map(RetrievedChunkMetadata::getFinalScore)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        ConfidenceMetadata confidence = ConfidenceMetadata.builder()
                .score(round(averageSelectedScore))
                .level(toConfidenceLevel(averageSelectedScore))
                .explanation(buildConfidenceExplanation(averageSelectedScore))
                .build();

        EvidenceMetadata evidence = EvidenceMetadata.builder()
                .totalRetrievedChunks(chunks.size())
                .usedChunks(selectedCount)
                .bm25Hits(bm25Hits)
                .vectorHits(vectorHits)
                .rerankedHits(rerankedHits)
                .coverage(chunks.isEmpty() ? 0.0 : round((double) selectedCount / chunks.size()))
                .build();

        SystemInsightsMetadata insights = SystemInsightsMetadata.builder()
                .partialAnswer(selectedCount < 2)
                .conflictingSources(false)
                .fallbackUsed(vectorHits == 0 && bm25Hits > 0)
                .fallbackReason(vectorHits == 0 && bm25Hits > 0 ? "Dense retrieval returned no usable chunks; lexical fallback contributed evidence." : null)
                .warnings(buildWarnings(chunks, selectedCount, vectorHits, bm25Hits))
                .build();

        return ExplainableQueryMetadata.builder()
                .queryEvolution(
                        queryContext.getTransformations().stream()
                                .map(t -> QueryTransformationView.builder()
                                        .type(t.type())
                                        .value(t.value())
                                        .metadata(t.metadata())
                                        .build())
                                .toList()
                )
                .retrievedChunks(chunks)
                .confidence(confidence)
                .evidence(evidence)
                .systemInsights(insights)
                .timings(queryContext.getStepMetrics())
                .build();
    }

    private ConfidenceLevel toConfidenceLevel(double score) {
        if (score >= 0.80) return ConfidenceLevel.HIGH;
        if (score >= 0.55) return ConfidenceLevel.MEDIUM;
        return ConfidenceLevel.LOW;
    }

    private String buildConfidenceExplanation(double score) {
        if (score >= 0.80) {
            return "High confidence because the selected evidence scored strongly and retrieval signals were consistent.";
        }
        if (score >= 0.55) {
            return "Moderate confidence because relevant evidence was found, but signal strength or agreement was mixed.";
        }
        return "Low confidence because the answer is based on limited or weakly ranked evidence.";
    }

    private List<String> buildWarnings(List<RetrievedChunkMetadata> chunks,
                                       int selectedCount,
                                       int vectorHits,
                                       int bm25Hits) {
        List<String> warnings = new ArrayList<>();

        if (chunks.isEmpty()) warnings.add("No chunks were retrieved.");
        if (selectedCount < 2) warnings.add("The final answer uses very limited evidence.");
        if (vectorHits == 0) warnings.add("Dense retrieval did not contribute usable chunks.");
        if (bm25Hits == 0) warnings.add("Lexical retrieval did not contribute usable chunks.");

        return warnings;
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
