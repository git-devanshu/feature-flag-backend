package com.featureflag.model.flags;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "flags", uniqueConstraints = {
                @UniqueConstraint(columnNames = {"environment_id", "flag_key"})
})
@NoArgsConstructor @AllArgsConstructor
@Getter @Setter @Builder
public class Flag {
    @Id @Column(nullable = false, length = 36)
    private String id;

    @Column(name = "environment_id", nullable = false, length = 36)
    private String environmentId;

    @Column(name = "flag_key", nullable = false)
    private String flagKey;

    @Column(name = "flag_name", nullable = false)
    private String flagName;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "flag_type", nullable = false)
    private FlagType flagType;

    @Column(name = "created_by", nullable = false, length = 36)
    private String createdById;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}
