package com.featureflag.model.flags;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "header_rules")
@NoArgsConstructor @AllArgsConstructor
@Getter @Setter @Builder
public class HeaderRule {
    @Id @Column(nullable = false, length = 36)
    private String id;

    @Column(name = "flag_id", nullable = false, length = 36)
    private String flagId;

    @Column(name = "rule_name")
    private String ruleName;

    @Column(name = "header_conditions", nullable = false)
    private String headerConditions;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}

/*

Store expression as string
eg "headers['User-Agent'].contains('Mobile') && headers['X-API-Version'] == 'v2'"

*/