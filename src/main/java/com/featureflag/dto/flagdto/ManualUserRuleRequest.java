package com.featureflag.dto.flagdto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record ManualUserRuleRequest(
        @NotBlank
        String ruleName,
        Map<String, Boolean> userValues
) implements RuleRequest {}
