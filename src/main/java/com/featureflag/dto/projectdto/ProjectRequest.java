package com.featureflag.dto.projectdto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProjectRequest(
        @NotBlank
        String name,
        @NotNull
        String description
) {}
