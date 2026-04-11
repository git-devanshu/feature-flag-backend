package com.featureflag.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.featureflag.dto.evaluationdto.*;
import com.featureflag.service.flagrules.FlagRuleHandler;
import jakarta.servlet.http.HttpServletRequest;
import com.featureflag.exception.ActionNotAllowedException;
import com.featureflag.exception.EnvironmentNotFoundException;
import com.featureflag.exception.FlagNotFoundException;
import com.featureflag.model.Environment;
import com.featureflag.model.flags.Flag;
import com.featureflag.repository.EnvironmentRepository;
import com.featureflag.repository.flags.FlagRepository;
import com.featureflag.service.flagrules.RuleHandlerFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class EvaluationService {
    private final EnvironmentRepository environmentRepository;
    private final FlagRepository flagRepository;
    private final RuleHandlerFactory ruleHandlerFactory;
    private final ObjectMapper objectMapper;

    public EvaluationResponse evaluate(String apiKey, EvaluationRequest request, HttpServletRequest rawRequest){
        rawRequest.setAttribute("logStartTime", System.currentTimeMillis());
        rawRequest.setAttribute("apiKey", apiKey);

        Optional<Environment> environmentOptional = environmentRepository.findByApiKey(apiKey);
        if(environmentOptional.isEmpty()){
            throw new EnvironmentNotFoundException("No environment found in any project");
        }

        rawRequest.setAttribute("environmentId", environmentOptional.get().getId());

        if(environmentOptional.get().getIsRevoked()){
            throw new ActionNotAllowedException("The API Key is revoked!");
        }

        Optional<Flag> flagOptional = flagRepository.findByEnvironmentIdAndFlagKey(environmentOptional.get().getId(), request.flagKey());
        if(flagOptional.isEmpty()){
            throw new FlagNotFoundException("No flag found with this flag key");
        }

        rawRequest.setAttribute("flagId", flagOptional.get().getId());

        RuntimeEvaluationContext context = buildRuntimeEvaluationContext(request.context(), rawRequest);

        JsonNode userContextJson = objectMapper.valueToTree(context);

        rawRequest.setAttribute("userContextJson", userContextJson);
        rawRequest.setAttribute("ipAddress", context.ip());

        FlagRuleHandler ruleHandler = ruleHandlerFactory.getHandler(flagOptional.get().getFlagType());
        String evaluationValue = ruleHandler.evaluateFlag(context, flagOptional.get().getId());

        return new EvaluationResponse(
                request.flagKey(),
                evaluationValue,
                LocalDateTime.now()
        );
    }


    private RuntimeEvaluationContext buildRuntimeEvaluationContext(EvaluationContext context, HttpServletRequest rawRequest){
        HashMap<String, Object> extractedHeaders = new HashMap<>();

        if(context.requiredHeaderKeys() != null) {
            for(String headerKey : context.requiredHeaderKeys()){
                String value = rawRequest.getHeader(headerKey);
                extractedHeaders.put(headerKey, value);
            }
        }

        String ipAddress = null;

        if(context.ipHeaderKey() != null) {
            String forwarded = rawRequest.getHeader(context.ipHeaderKey());
            if (forwarded != null) {
                ipAddress = forwarded.contains(",") ? forwarded.split(",")[0].trim() : forwarded.trim();
            }
        }

        if(ipAddress == null) ipAddress = rawRequest.getRemoteAddr();

        return new RuntimeEvaluationContext(
                context.userId(),
                context.attributes(),
                extractedHeaders,
                ipAddress
        );
    }
}
