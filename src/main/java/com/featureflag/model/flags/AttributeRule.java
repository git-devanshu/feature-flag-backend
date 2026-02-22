package com.featureflag.model.flags;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "attribute_rules")
@NoArgsConstructor @AllArgsConstructor
@Getter @Setter @Builder
public class AttributeRule {
    @Id @Column(nullable = false, length = 36)
    private String id;

    @Column(name = "flag_id", nullable = false, length = 36)
    private String flagId;

    @Column(name = "rule_name")
    private String ruleName;

    @Column(nullable = false)
    private String expression;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}

/*

Store expression as string
eg "user.country == 'US' && user.subscription_tier == 'premium'"

*/