package com.featureflag.dto.authdto;

// this role and name are kept separate to be used on the frontend
public record LoginResponse(
        String token,
        String role,
        String name
) {}
