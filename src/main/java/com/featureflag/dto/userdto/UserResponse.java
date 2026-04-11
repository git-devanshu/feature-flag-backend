package com.featureflag.dto.userdto;

public record UserResponse(
        String id,
        String email,
        String name,
        String createdAt,
        Boolean isActive
) {}
