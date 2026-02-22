package com.featureflag.service.flagrules;

import com.featureflag.dto.evaluationdto.RuntimeEvaluationContext;
import com.featureflag.dto.flagdto.*;
import com.featureflag.exception.FlagEvaluationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.featureflag.repository.flags.IPRuleRepository;
import com.featureflag.exception.FlagNotFoundException;
import com.featureflag.model.flags.IPRule;
import java.util.Optional;
import java.util.UUID;


@Component
@RequiredArgsConstructor
public class IPRuleHandlerHandler implements FlagRuleHandler {
    private final IPRuleRepository ipRuleRepository;

    @Override
    public void createRule(String flagId, RuleRequest rulePayload){
        IPRuleRequest payload = (IPRuleRequest) rulePayload;

        IPRule ipRule = IPRule.builder()
                .id(UUID.randomUUID().toString())
                .flagId(flagId)
                .ruleName(payload.ruleName())
                .ipRange(payload.ipRange())
                .returnValue(payload.returnValue())
                .build();

        ipRuleRepository.save(ipRule);
    }

    @Override
    public void updateRule(String flagId, RuleRequest rulePayload){
        Optional<IPRule> rule = ipRuleRepository.findByFlagId(flagId);
        if(rule.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        IPRuleRequest payload = (IPRuleRequest) rulePayload;
        IPRule ipRule = rule.get();

        ipRule.setRuleName(payload.ruleName());
        ipRule.setIpRange(payload.ipRange());
        ipRule.setReturnValue(payload.returnValue());

        ipRuleRepository.save(ipRule);
    }

    @Override
    public RuleResponse getRule(String flagId){
        Optional<IPRule> rule = ipRuleRepository.findByFlagId(flagId);
        if(rule.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        IPRule ipRule = rule.get();

        return new IPRuleResponse(
                ipRule.getId(),
                ipRule.getRuleName(),
                ipRule.getIpRange(),
                ipRule.getReturnValue(),
                ipRule.getCreatedAt().toLocalDate().toString()
        );
    }

    @Override
    public String evaluateFlag(RuntimeEvaluationContext context, String flagId) {
        if(context.ip() == null || context.ip().isBlank()){
            throw new FlagEvaluationException("IP address is missing in the request");
        }

        Optional<IPRule> ruleOptional = ipRuleRepository.findByFlagId(flagId);
        if (ruleOptional.isEmpty()) {
            throw new FlagNotFoundException("No rule can be found for this flag");
        }

        IPRule rule = ruleOptional.get();
        boolean match = isIpInCidr(context.ip(), rule.getIpRange());

        return match ? rule.getReturnValue().toString() : "false";
    }

    private boolean isIpInCidr(String ip, String cidr){
        String[] parts = cidr.split("/");
        String cidrIp = parts[0];
        int prefix = Integer.parseInt(parts[1]);

        long ipLong = ipToLong(ip);
        long cidrIpLong = ipToLong(cidrIp);
        long mask = -1L << (32 - prefix);

        return (ipLong & mask) == (cidrIpLong & mask);
    }

    private long ipToLong(String ip){
        String[] octets = ip.split("\\.");
        return (Long.parseLong(octets[0]) << 24) | (Long.parseLong(octets[1]) << 16)
                | (Long.parseLong(octets[2]) << 8) | Long.parseLong(octets[3]);
    }
}
