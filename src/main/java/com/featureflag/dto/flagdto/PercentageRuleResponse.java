package com.featureflag.dto.flagdto;

import java.util.Map;

public record PercentageRuleResponse(
        String id,
        String ruleName,
        Map<String, Integer> distributionGroups,
        String createdAt
) implements RuleResponse {}
