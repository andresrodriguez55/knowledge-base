package io.knowledge_copilot.data.entity;

import io.knowledge_copilot.data.enums.FileExtensionCode;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class FileExtension extends BaseEntity {
    @Enumerated(EnumType.STRING)
    private FileExtensionCode code;
}
