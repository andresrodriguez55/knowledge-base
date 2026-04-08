package io.knowledge_copilot.data.enums;

import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum FileExtensionCode {
    md,
    pdf,
    txt,
    odt,
    docx,
    pptx;

    private static final Map<String, FileExtensionCode> LOOKUP =
            Arrays.stream(FileExtensionCode.values())
                    .collect(Collectors.toMap(
                            FileExtensionCode::name,
                            Function.identity()));

    public static Optional<FileExtensionCode> findByCode(String code) {
        if (!StringUtils.hasText(code)) {
            return Optional.empty();
        }
        return Optional.ofNullable(LOOKUP.get(code));
    }
}
