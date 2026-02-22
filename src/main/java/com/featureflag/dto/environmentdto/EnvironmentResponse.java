package com.featureflag.dto.environmentdto;

public record EnvironmentResponse(
        String id,
        String projectId,
        String name,
        String apiKey,
        Boolean isRevoked,
        String createdAt
) {}
