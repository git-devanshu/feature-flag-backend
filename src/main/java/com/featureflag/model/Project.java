package com.featureflag.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "projects")
@NoArgsConstructor @AllArgsConstructor
@Getter @Setter @Builder
public class Project {
    @Id @Column(length = 36, nullable = false)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = true)
    private String description;

    @Column(name = "created_by", length = 36, nullable = false)
    private String createdById;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}
