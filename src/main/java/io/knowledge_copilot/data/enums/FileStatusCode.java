package io.knowledge_copilot.data.enums;

import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum FileStatusCode {
    UPLOADED,
    PROCESSING,
    COMPLETED,
    FAILED;

    private static final Map<String, FileStatusCode> LOOKUP =
            Arrays.stream(FileStatusCode.values())
                    .collect(Collectors.toMap(
                            FileStatusCode::name,
                            Function.identity()));

    public static Optional<FileStatusCode> findByCode(String code) {
        if (!StringUtils.hasText(code)) {
            return Optional.empty();
        }
        return Optional.ofNullable(LOOKUP.get(code));
    }
}
