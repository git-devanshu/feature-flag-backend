package com.featureflag.dto.flagdto;

import com.featureflag.model.flags.FlagType;

public record FlagResponse(
        String id,
        String environmentId,
        String flagKey,
        String flagName,
        String description,
        FlagType flagType,
        String createdById,
        String createdAt,
        RuleResponse flagRules
) {}
