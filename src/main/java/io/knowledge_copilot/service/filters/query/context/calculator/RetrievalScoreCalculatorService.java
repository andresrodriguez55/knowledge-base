package io.knowledge_copilot.service.filters.query.context.calculator;

import io.knowledge_copilot.service.filters.query.context.QueryContext;
import io.knowledge_copilot.service.filters.query.context.retrieved.CitationScoreLevel;
import io.knowledge_copilot.service.filters.query.context.retrieved.RetrievedChunkMetadata;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class RetrievalScoreCalculatorService {
    public void finalizeScores(QueryContext queryContext) {
        List<RetrievedChunkMetadata> retrievedChunks = queryContext.getRetrievedChunkMap().values().stream().toList();
        double maxBm25 = retrievedChunks.stream()
                .map(RetrievedChunkMetadata::getBm25Score)
                .filter(score -> score != null && score > 0.0)
                .max(Double::compareTo)
                .orElse(0.0);
        double maxVector = retrievedChunks.stream()
                .map(RetrievedChunkMetadata::getVectorScore)
                .filter(score -> score != null && score > 0.0)
                .max(Double::compareTo)
                .orElse(0.0);
        double maxRerank = retrievedChunks.stream()
                .map(RetrievedChunkMetadata::getRerankScore)
                .filter(score -> score != null && score > 0.0)
                .max(Double::compareTo)
                .orElse(0.0);

        List<RetrievedChunkMetadata> chunks = retrievedChunks.stream()
                .peek(chunk -> computeFinalScore(chunk, maxBm25, maxVector, maxRerank))
                .sorted(Comparator.comparing(
                        RetrievedChunkMetadata::getFinalScore,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        int topUsed = Math.min(5, chunks.size());

        for (int i = 0; i < chunks.size(); i++) {
            RetrievedChunkMetadata chunk = chunks.get(i);
            boolean selected = i < topUsed;
            chunk.setSelectedForAnswer(selected);

            if (selected) {
                chunk.setSelectionReason(buildReason(chunk));
                chunk.setScoreLevel(toScoreLevel(chunk.getFinalScore()));
            }
        }
    }

    private void computeFinalScore(RetrievedChunkMetadata chunk,
                                   double maxBm25,
                                   double maxVector,
                                   double maxRerank) {
        double bm25 = normalizeByObservedMax(chunk.getBm25Score(), maxBm25);
        double vector = normalizeByObservedMax(chunk.getVectorScore(), maxVector);
        double rerank = normalizeByObservedMax(chunk.getRerankScore(), maxRerank);
        double hybridBonus = hybridBonus(chunk);

        double weightedSignals = 0.0;
        double totalWeight = 0.0;
        if (chunk.getBm25Score() != null) {
            weightedSignals += 0.35 * bm25;
            totalWeight += 0.35;
        }
        if (chunk.getVectorScore() != null) {
            weightedSignals += 0.35 * vector;
            totalWeight += 0.35;
        }
        if (chunk.getRerankScore() != null) {
            weightedSignals += 0.30 * rerank;
            totalWeight += 0.30;
        }

        double normalizedSignal = totalWeight == 0.0 ? 0.0 : weightedSignals / totalWeight;
        double finalScore = 0.85 * normalizedSignal + 0.15 * hybridBonus;

        chunk.setFinalScore(round(finalScore));
    }

    private double normalizeByObservedMax(Double score, double observedMax) {
        if (score == null || score <= 0.0) {
            return 0.0;
        }
        if (observedMax <= 0.0) {
            return Math.min(score, 1.0);
        }
        if (observedMax <= 1.0) {
            return Math.min(score / observedMax, 1.0);
        }
        if (score <= 1.0) {
            return score;
        }
        return Math.min(score / observedMax, 1.0);
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }

    private CitationScoreLevel toScoreLevel(Double score) {
        if (score == null) {
            return CitationScoreLevel.LOW;
        }
        if (score >= 0.80) {
            return CitationScoreLevel.HIGH;
        }
        if (score >= 0.55) {
            return CitationScoreLevel.MEDIUM;
        }
        return CitationScoreLevel.LOW;
    }

    private String buildReason(RetrievedChunkMetadata chunk) {
        if (chunk.getRerankScore() != null && chunk.getVectorScore() != null && chunk.getBm25Score() != null) {
            return "Selected due to strong hybrid agreement across BM25, vector retrieval, and reranking.";
        }
        if (chunk.getRerankScore() != null && chunk.getVectorScore() != null) {
            return "Selected due to strong semantic relevance reinforced by reranking.";
        }
        if (chunk.getBm25Score() != null && chunk.getVectorScore() != null) {
            return "Selected due to hybrid lexical and semantic relevance.";
        }
        if (chunk.getVectorScore() != null) {
            return "Selected due to semantic similarity.";
        }
        if (chunk.getBm25Score() != null) {
            return "Selected due to keyword overlap.";
        }
        return "Selected as relevant evidence.";
    }

    private double hybridBonus(RetrievedChunkMetadata chunk) {
        int count = 0;
        if (chunk.isRetrievedByBm25()) count++;
        if (chunk.isRetrievedByVector()) count++;
        if (chunk.isReranked()) count++;
        return count / 3.0;
    }
}
