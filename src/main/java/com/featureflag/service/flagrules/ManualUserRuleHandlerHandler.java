package com.featureflag.service.flagrules;

import com.featureflag.exception.FlagEvaluationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.featureflag.dto.flagdto.*;
import com.featureflag.repository.flags.ManualUserRuleRepository;
import com.featureflag.model.flags.ManualUserRule;
import com.featureflag.exception.FlagNotFoundException;
import com.featureflag.dto.evaluationdto.RuntimeEvaluationContext;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
public class ManualUserRuleHandlerHandler implements FlagRuleHandler {
    private final ManualUserRuleRepository manualUserRuleRepository;

    @Override
    public void createRule(String flagId, RuleRequest rulePayload){
        ManualUserRuleRequest payload = (ManualUserRuleRequest) rulePayload;

        List<ManualUserRule> rows = payload.userValues().entrySet().stream()
                .map(entry -> ManualUserRule.builder()
                        .id(UUID.randomUUID().toString())
                        .flagId(flagId)
                        .ruleName(payload.ruleName())
                        .userId(entry.getKey())
                        .returnValue(entry.getValue())
                        .build()
                ).toList();

        manualUserRuleRepository.saveAll(rows);
    }

    @Override
    public void updateRule(String flagId, RuleRequest rulePayload){
        List<ManualUserRule> existingRules = manualUserRuleRepository.findAllByFlagId(flagId);
        if (existingRules.isEmpty()) {
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        manualUserRuleRepository.deleteByFlagId(flagId);
        ManualUserRuleRequest payload = (ManualUserRuleRequest) rulePayload;

        List<ManualUserRule> updatedRows = payload.userValues().entrySet().stream()
                .map(entry -> ManualUserRule.builder()
                        .id(UUID.randomUUID().toString())
                        .flagId(flagId)
                        .ruleName(payload.ruleName())
                        .userId(entry.getKey())
                        .returnValue(entry.getValue())
                        .build()
                ).toList();

        manualUserRuleRepository.saveAll(updatedRows);
    }

    @Override
    public RuleResponse getRule(String flagId){
        List<ManualUserRule> rules = manualUserRuleRepository.findAllByFlagId(flagId);
        if(rules.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        String ruleName = rules.getFirst().getRuleName();
        String createdAt = rules.getFirst().getCreatedAt().toLocalDate().toString();

        Map<String, Boolean> userValues = rules.stream()
                .collect(Collectors.toMap(
                        ManualUserRule::getUserId,
                        ManualUserRule::getReturnValue
                ));

        return new ManualUserRuleResponse(
                ruleName,
                userValues,
                createdAt
        );
    }

    @Override
    public String evaluateFlag(RuntimeEvaluationContext context, String flagId) {
        if(context.userId() == null || context.userId().isBlank()) {
            throw new FlagEvaluationException("User ID required for evaluation is missing");
        }

        String userId = context.userId();

        Optional<ManualUserRule> ruleOptional = manualUserRuleRepository.findByFlagIdAndUserId(flagId, userId);

        return ruleOptional.isEmpty() ? "false" : ruleOptional.get().getReturnValue().toString();
    }
}
