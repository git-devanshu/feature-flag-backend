package com.featureflag.dto.evaluationdto;

import jakarta.validation.constraints.NotBlank;

public record EvaluationRequest(
        @NotBlank
        String flagKey,
        EvaluationContext context
) {}
