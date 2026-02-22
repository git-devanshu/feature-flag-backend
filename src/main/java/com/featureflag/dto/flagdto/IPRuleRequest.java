package com.featureflag.dto.flagdto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record IPRuleRequest(
        @NotBlank
        String ruleName,
        @NotBlank
        String ipRange,
        @NotNull
        Boolean returnValue
) implements RuleRequest {}
