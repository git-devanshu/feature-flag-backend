package com.featureflag.dto.flagdto;

import java.util.Map;

public record ManualUserRuleResponse(
        String ruleName,
        Map<String, Boolean> userValues,
        String createdAt
) implements RuleResponse {}
