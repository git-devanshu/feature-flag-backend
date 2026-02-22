package com.featureflag.service.flagrules;

import com.featureflag.exception.FlagEvaluationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.featureflag.dto.flagdto.*;
import com.googlecode.aviator.AviatorEvaluator;
import com.featureflag.exception.FlagNotFoundException;
import com.featureflag.model.flags.AttributeRule;
import com.featureflag.repository.flags.AttributeRuleRepository;
import com.featureflag.dto.evaluationdto.RuntimeEvaluationContext;
import java.util.Optional;
import java.util.UUID;


@Component
@RequiredArgsConstructor
public class AttributeRuleHandlerHandler implements FlagRuleHandler {
    private final AttributeRuleRepository attributeRuleRepository;

    @Override
    public void createRule(String flagId, RuleRequest rulePayload){
        AttributeRuleRequest payload = (AttributeRuleRequest) rulePayload;

        AttributeRule attributeRule = AttributeRule.builder()
                .id(UUID.randomUUID().toString())
                .flagId(flagId)
                .ruleName(payload.ruleName())
                .expression(payload.expression())
                .build();

        attributeRuleRepository.save(attributeRule);
    }

    @Override
    public void updateRule(String flagId, RuleRequest rulePayload){
        Optional<AttributeRule> rule = attributeRuleRepository.findByFlagId(flagId);
        if(rule.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        AttributeRuleRequest payload = (AttributeRuleRequest) rulePayload;
        AttributeRule attributeRule = rule.get();

        attributeRule.setRuleName(payload.ruleName());
        attributeRule.setExpression(payload.expression());

        attributeRuleRepository.save(attributeRule);
    }

    @Override
    public RuleResponse getRule(String flagId){
        Optional<AttributeRule> rule = attributeRuleRepository.findByFlagId(flagId);
        if(rule.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        AttributeRule attributeRule = rule.get();

        return new AttributeRuleResponse(
                attributeRule.getId(),
                attributeRule.getRuleName(),
                attributeRule.getExpression(),
                attributeRule.getCreatedAt().toLocalDate().toString()
        );
    }

    @Override
    public String evaluateFlag(RuntimeEvaluationContext context, String flagId) {
        if(context.attributes() == null || context.attributes().isEmpty()){
            throw new FlagEvaluationException("Attributes required for evaluation are missing");
        }

        Optional<AttributeRule> ruleOptional = attributeRuleRepository.findByFlagId(flagId);
        if(ruleOptional.isEmpty()){
            throw new FlagNotFoundException("No rule can be found for this flag");
        }

        AttributeRule rule = ruleOptional.get();

        Object result = AviatorEvaluator.execute(rule.getExpression(), context.attributes());

        return (result instanceof Boolean b) ? b.toString() : "false";
    }
}
