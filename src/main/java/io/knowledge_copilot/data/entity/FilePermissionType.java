package io.knowledge_copilot.data.entity;

import io.knowledge_copilot.data.enums.FilePermissionTypeCode;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class FilePermissionType extends BaseEntity {
    @Enumerated(EnumType.STRING)
    private FilePermissionTypeCode code;
}
