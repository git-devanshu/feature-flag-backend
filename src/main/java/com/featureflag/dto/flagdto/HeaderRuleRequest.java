package com.featureflag.dto.flagdto;

import jakarta.validation.constraints.NotBlank;

public record HeaderRuleRequest(
        @NotBlank
        String ruleName,
        @NotBlank
        String headerConditions
) implements RuleRequest {}
