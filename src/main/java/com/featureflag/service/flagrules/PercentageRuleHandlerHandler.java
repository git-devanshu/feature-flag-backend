package com.featureflag.service.flagrules;

import com.featureflag.exception.FlagEvaluationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.featureflag.dto.evaluationdto.RuntimeEvaluationContext;
import com.featureflag.dto.flagdto.*;
import com.featureflag.exception.FlagNotFoundException;
import com.featureflag.model.flags.PercentageRule;
import com.featureflag.repository.flags.PercentageRuleRepository;
import java.util.*;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
public class PercentageRuleHandlerHandler implements FlagRuleHandler {
    private final PercentageRuleRepository percentageRuleRepository;
    private static final int FNV_OFFSET_BASIS = 0x811c9dc5;
    private static final int FNV_PRIME = 0x01000193;


    @Override
    public void createRule(String flagId, RuleRequest rulePayload) {
        PercentageRuleRequest payload = (PercentageRuleRequest) rulePayload;

        Map<String, Integer> sortedGroups = payload.distributionGroups().entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));

        PercentageRule rule = PercentageRule.builder()
                .id(UUID.randomUUID().toString())
                .flagId(flagId)
                .ruleName(payload.ruleName())
                .distributionGroups(sortedGroups)
                .build();

        percentageRuleRepository.save(rule);
    }

    @Override
    public void updateRule(String flagId, RuleRequest rulePayload) {
        Optional<PercentageRule> rule = percentageRuleRepository.findByFlagId(flagId);
        if(rule.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        PercentageRuleRequest payload = (PercentageRuleRequest) rulePayload;
        PercentageRule percentageRule = rule.get();

        Map<String, Integer> sortedGroups = payload.distributionGroups().entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));

        percentageRule.setRuleName(payload.ruleName());
        percentageRule.setDistributionGroups(sortedGroups);

        percentageRuleRepository.save(percentageRule);
    }

    @Override
    public RuleResponse getRule(String flagId) {
        Optional<PercentageRule> rule = percentageRuleRepository.findByFlagId(flagId);
        if(rule.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        PercentageRule percentageRule = rule.get();

        return new PercentageRuleResponse(
                percentageRule.getId(),
                percentageRule.getRuleName(),
                percentageRule.getDistributionGroups(),
                percentageRule.getCreatedAt().toLocalDate().toString()
        );
    }

    @Override
    public String evaluateFlag(RuntimeEvaluationContext context, String flagId) {
        if(context.userId() == null || context.userId().isBlank()) {
            throw new FlagEvaluationException("User ID required for evaluation is missing");
        }

        Optional<PercentageRule> ruleOptional = percentageRuleRepository.findByFlagId(flagId);
        if (ruleOptional.isEmpty()) {
            throw new FlagNotFoundException("No rule can be found for this flag");
        }

        PercentageRule rule = ruleOptional.get();
        Map<String, Integer> groups = rule.getDistributionGroups();

        String userId = context.userId();
        String inputString = flagId + ":" + userId;
        int hash = fnv1aHash(inputString);
        int bucket = Math.abs(hash % 100);

        int cumulative = 0;
        for(Map.Entry<String, Integer> entry : groups.entrySet()){
            cumulative += entry.getValue();
            if(bucket < cumulative){
                return entry.getKey();
            }
        }

        return groups.keySet().iterator().next();
    }

    private int fnv1aHash(String input) {
        int hash = FNV_OFFSET_BASIS;

        for (int i = 0; i < input.length(); i++) {
            hash ^= input.charAt(i);
            hash *= FNV_PRIME;
        }

        return hash & 0xffffffff;
    }
}

