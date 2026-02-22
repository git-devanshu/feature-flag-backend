package com.featureflag.dto.flagdto;

import jakarta.validation.constraints.NotBlank;

public record AttributeRuleRequest(
        @NotBlank
        String ruleName,
        @NotBlank
        String expression
) implements RuleRequest {}
