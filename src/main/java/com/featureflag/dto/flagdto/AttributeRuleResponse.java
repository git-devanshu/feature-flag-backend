package com.featureflag.dto.flagdto;

public record AttributeRuleResponse(
        String id,
        String ruleName,
        String expression,
        String createdAt
) implements RuleResponse {}
