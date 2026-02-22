package com.featureflag.dto.flagdto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record PercentageRuleRequest(
        @NotBlank
        String ruleName,
        Map<String, Integer> distributionGroups
) implements RuleRequest {}
