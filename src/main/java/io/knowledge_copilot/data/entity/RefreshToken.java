package io.knowledge_copilot.data.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken extends BaseEntity {
    private String username;
    private String token;
    private Instant expiresAt;
    private Boolean revoked;

    @ManyToOne
    @JoinColumn(name = "replaced_by_id")
    private RefreshToken replacedBy;
}
