package io.knowledge_copilot.data.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
public class LdapGroup extends BaseEntity {
    private String name;
}