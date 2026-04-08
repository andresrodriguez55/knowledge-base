package io.knowledge_copilot.data.dto.enums;

public enum CitationScoreLevel {
    UNKNOWN, VERY_BAD, BAD, INTERMEDIATE, GOOD, VERY_GOOD;

    public static CitationScoreLevel of(Double value) {
        return switch (value) {
            case null -> UNKNOWN;
            case Double v when v < 0.2 -> VERY_BAD;
            case Double v when v < 0.4 -> BAD;
            case Double v when v < 0.6 -> INTERMEDIATE;
            case Double v when v < 0.8 -> GOOD;
            default -> VERY_GOOD;
        };
    }
}
