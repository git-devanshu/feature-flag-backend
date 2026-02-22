package com.featureflag.service.flagrules;

import com.featureflag.dto.evaluationdto.RuntimeEvaluationContext;
import com.featureflag.exception.FlagEvaluationException;
import com.googlecode.aviator.AviatorEvaluator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.featureflag.dto.flagdto.*;
import com.featureflag.exception.FlagNotFoundException;
import com.featureflag.model.flags.HeaderRule;
import com.featureflag.repository.flags.HeaderRuleRepository;
import java.util.Optional;
import java.util.UUID;


@Component
@RequiredArgsConstructor
public class HeaderRuleHandlerHandler implements FlagRuleHandler {
    private final HeaderRuleRepository headerRuleRepository;

    @Override
    public void createRule(String flagId, RuleRequest rulePayload){
        HeaderRuleRequest payload = (HeaderRuleRequest) rulePayload;

        HeaderRule headerRule = HeaderRule.builder()
                .id(UUID.randomUUID().toString())
                .flagId(flagId)
                .ruleName(payload.ruleName())
                .headerConditions(payload.headerConditions())
                .build();

        headerRuleRepository.save(headerRule);
    }

    @Override
    public void updateRule(String flagId, RuleRequest rulePayload){
        Optional<HeaderRule> rule = headerRuleRepository.findByFlagId(flagId);
        if(rule.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        HeaderRuleRequest payload = (HeaderRuleRequest) rulePayload;
        HeaderRule headerRule = rule.get();

        headerRule.setRuleName(payload.ruleName());
        headerRule.setHeaderConditions(payload.headerConditions());

        headerRuleRepository.save(headerRule);
    }

    @Override
    public RuleResponse getRule(String flagId){
        Optional<HeaderRule> rule = headerRuleRepository.findByFlagId(flagId);
        if(rule.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        HeaderRule headerRule = rule.get();

        return new HeaderRuleResponse(
                headerRule.getId(),
                headerRule.getRuleName(),
                headerRule.getHeaderConditions(),
                headerRule.getCreatedAt().toLocalDate().toString()
        );
    }

    @Override
    public String evaluateFlag(RuntimeEvaluationContext context, String flagId) {
        if(context.extractedHeaders() == null || context.extractedHeaders().isEmpty()){
            throw new FlagEvaluationException("Headers required for evaluation are missing");
        }

        Optional<HeaderRule> ruleOptional = headerRuleRepository.findByFlagId(flagId);
        if(ruleOptional.isEmpty()){
            throw new FlagNotFoundException("No rule can be found for this flag");
        }

        HeaderRule rule = ruleOptional.get();

        Object result = AviatorEvaluator.execute(rule.getHeaderConditions(), context.extractedHeaders());

        return (result instanceof Boolean b) ? b.toString() : "false";
    }
}
