package com.featureflag.service.flagrules;

import com.featureflag.dto.evaluationdto.EvaluationRequest;
import com.featureflag.dto.evaluationdto.EvaluationResponse;
import com.featureflag.dto.evaluationdto.RuntimeEvaluationContext;
import com.featureflag.dto.flagdto.RuleRequest;
import com.featureflag.dto.flagdto.RuleResponse;

public interface FlagRuleHandler {
    void createRule(String flagId, RuleRequest rulePayload);
    void updateRule(String flagId, RuleRequest rulePayload);
    RuleResponse getRule(String flagId);
    String evaluateFlag(RuntimeEvaluationContext context, String flagId);
}
