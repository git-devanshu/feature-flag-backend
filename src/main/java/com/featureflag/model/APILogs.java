package com.featureflag.model;

import com.fasterxml.jackson.annotation.JsonRawValue;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "api_logs")
@NoArgsConstructor @AllArgsConstructor
@Getter @Setter @Builder
public class APILogs {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "environment_id", nullable = false, length = 36)
    private String environmentId;

    @Column(name = "flag_id", length = 36)
    private String flagId;

    @Column(name = "api_key", nullable = false, length = 64)
    private String apiKey;

    @Column(name = "endpoint", nullable = false, length = 100)
    private String endpoint;

    @JsonRawValue
    @Column(name = "user_context", columnDefinition = "json")
    private String userContext;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "response_time")
    private Integer responseTime;

    @Column(name = "status_code")
    private Integer statusCode;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
