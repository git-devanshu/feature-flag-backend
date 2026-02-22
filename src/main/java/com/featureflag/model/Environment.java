package com.featureflag.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "environments")
@NoArgsConstructor @AllArgsConstructor
@Getter @Setter @Builder
public class Environment {
    @Id @Column(length = 36, nullable = false)
    private String id;

    @Column(name = "project_id", length = 36, nullable = false)
    private String projectId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private EnvironmentType name;

    @Column(name = "api_key", length = 64, nullable = false, unique = true)
    private String apiKey;

    @Column(name = "is_revoked")
    private Boolean isRevoked;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}
