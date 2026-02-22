package com.featureflag.dto.flagdto;

public record HeaderRuleResponse(
        String id,
        String ruleName,
        String headerConditions,
        String createdAt
) implements RuleResponse {}
