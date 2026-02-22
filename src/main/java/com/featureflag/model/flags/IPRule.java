package com.featureflag.model.flags;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "ip_rules")
@NoArgsConstructor @AllArgsConstructor
@Getter @Setter @Builder
public class IPRule {
    @Id @Column(nullable = false, length = 36)
    private String id;

    @Column(name = "flag_id", nullable = false, length = 36)
    private String flagId;

    @Column(name = "rule_name")
    private String ruleName;

    @Column(name = "ip_range", nullable = false, length = 100)
    private String ipRange;

    @Column(name = "return_value", nullable = false)
    private Boolean returnValue;

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;
}

/*

Example of IP range storing

-- /24 subnet (256 IPs: 192.168.1.0 - 192.168.1.255)
INSERT INTO ip_rules (flag_id, ip_range, return_value)
VALUES ('flag-uuid-123', '192.168.1.0/24', true);

*/