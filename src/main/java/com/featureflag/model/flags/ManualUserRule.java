package com.featureflag.model.flags;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "manual_user_rules")
@NoArgsConstructor @AllArgsConstructor
@Getter @Setter @Builder
public class ManualUserRule {
    @Id @Column(nullable = false, length = 36)
    private String id;

    @Column(name = "flag_id", nullable = false, length = 36)
    private String flagId;

    @Column(name = "rule_name")
    private String ruleName;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "return_value", nullable = false)
    private Boolean returnValue;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}

/*

One row per user not per rule
add the Boolean value to return for each user here itself

*/