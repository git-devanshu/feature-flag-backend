package com.featureflag.dto.flagdto;

public record IPRuleResponse(
        String id,
        String ruleName,
        String ipRange,
        Boolean returnValue,
        String createdAt
) implements RuleResponse {}
