package com.featureflag.dto.projectdto;

public record ProjectResponse(
        String id,
        String name,
        String description,
        String createdById,
        String createdAt
) {}
