package com.featureflag.model.flags;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.Map;


@Entity
@Table(name = "percentage_rules")
@NoArgsConstructor @AllArgsConstructor
@Getter @Setter @Builder
public class PercentageRule {
    @Id @Column(nullable = false, length = 36)
    private String id;

    @Column(name = "flag_id", nullable = false, length = 36)
    private String flagId;

    @Column(name = "rule_name")
    private String ruleName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "distribution_groups", nullable = false, columnDefinition = "json")
    private Map<String, Integer> distributionGroups;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}

/*

example of JSON for groups

[
  { "group": "A", "percentage": 50, "returnValue": "group_A" },
  { "group": "B", "percentage": 20, "returnValue": "group_B" },
  { "group": "C", "percentage": 30, "returnValue": "group_C" }
]

impose application level check for sum % = 100

*/