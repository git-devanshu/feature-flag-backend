package com.featureflag.model;

import org.hibernate.annotations.JdbcTypeCode;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.type.SqlTypes;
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

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "user_context", columnDefinition = "json")
    private JsonNode userContext;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "response_time")
    private Integer responseTime;

    @Column(name = "status_code")
    private Integer statusCode;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
