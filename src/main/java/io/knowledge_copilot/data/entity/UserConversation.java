package io.knowledge_copilot.data.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class UserConversation extends BaseEntity {
    private String username;
    private String conversationId;
    private String title;
}
