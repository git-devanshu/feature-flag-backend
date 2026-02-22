package com.featureflag.dto.flagdto;

import com.featureflag.model.flags.FlagType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

public record FlagRequest(
        @NotBlank
        String environmentId,
        @NotBlank
        String flagKey,
        @NotBlank
        String flagName,
        @NotNull
        String description,
        @NotNull
        FlagType flagType,

        @Valid
        @JsonTypeInfo(
                use = JsonTypeInfo.Id.NAME,
                include = JsonTypeInfo.As.EXTERNAL_PROPERTY,
                property = "flagType",
                visible = true
        )
        @JsonSubTypes({
                @JsonSubTypes.Type(value = AttributeRuleRequest.class, name = "ATTRIBUTE"),
                @JsonSubTypes.Type(value = HeaderRuleRequest.class, name = "HEADER_BASED"),
                @JsonSubTypes.Type(value = IPRuleRequest.class, name = "IP_BASED"),
                @JsonSubTypes.Type(value = ManualUserRuleRequest.class, name = "MANUAL_USERS"),
                @JsonSubTypes.Type(value = PercentageRuleRequest.class, name = "PERCENTAGE")
        })
        RuleRequest flagRules
) {}
