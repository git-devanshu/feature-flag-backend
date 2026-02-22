package com.featureflag.dto.authdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Email
        String email,
        @Size(min=8, max=30)
        String password,
        @NotBlank
        String name
) {}
