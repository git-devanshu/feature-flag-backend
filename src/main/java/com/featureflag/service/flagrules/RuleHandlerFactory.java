package com.featureflag.service.flagrules;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.featureflag.model.flags.FlagType;


@Component
@RequiredArgsConstructor
public class RuleHandlerFactory {
    private final AttributeRuleHandlerHandler attributeRuleHandler;
    private final HeaderRuleHandlerHandler headerRuleHandler;
    private final IPRuleHandlerHandler ipRuleHandler;
    private final ManualUserRuleHandlerHandler manualUserRuleHandler;
    private final PercentageRuleHandlerHandler percentageRuleHandler;

    public FlagRuleHandler getHandler(FlagType type) {
        return switch (type) {
            case ATTRIBUTE -> attributeRuleHandler;
            case HEADER_BASED -> headerRuleHandler;
            case IP_BASED -> ipRuleHandler;
            case MANUAL_USERS -> manualUserRuleHandler;
            case PERCENTAGE -> percentageRuleHandler;
        };
    }
}
