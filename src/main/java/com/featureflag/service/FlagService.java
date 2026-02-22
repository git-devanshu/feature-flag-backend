package com.featureflag.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.featureflag.dto.flagdto.FlagResponse;
import com.featureflag.dto.flagdto.FlagRequest;
import com.featureflag.dto.flagdto.RuleResponse;
import com.featureflag.exception.FlagNotFoundException;
import com.featureflag.exception.ActionNotAllowedException;
import com.featureflag.model.flags.Flag;
import com.featureflag.security.AuthContext;
import com.featureflag.service.flagrules.FlagRuleHandler;
import com.featureflag.service.flagrules.RuleHandlerFactory;
import com.featureflag.repository.flags.FlagRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class FlagService {
    private final FlagRepository flagRepository;
    private final RuleHandlerFactory ruleHandlerFactory;
    private final AuthContext authContext;

    @Transactional
    public void createFlag(FlagRequest request){
        String flagId = UUID.randomUUID().toString();
        String userId = authContext.getCurrentUserId();
        FlagRuleHandler flagRuleHandler = ruleHandlerFactory.getHandler(request.flagType());

        Flag flag = Flag.builder()
                .id(flagId)
                .environmentId(request.environmentId())
                .flagKey(request.flagKey())
                .flagName(request.flagName())
                .description(request.description())
                .flagType(request.flagType())
                .createdById(userId)
                .build();

        flagRepository.save(flag);
        flagRuleHandler.createRule(flagId, request.flagRules());
    }

    @Transactional
    public void updateFlag(String id, FlagRequest request){
        Optional<Flag> flagOptional = flagRepository.findById(id);
        if(flagOptional.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        Flag flag = flagOptional.get();
        String userId = authContext.getCurrentUserId();
        FlagRuleHandler flagRuleHandler = ruleHandlerFactory.getHandler(request.flagType());

        if(!flag.getCreatedById().equals(userId)){
            throw new ActionNotAllowedException("You are not allowed to update this flag");
        }

        flag.setFlagKey(request.flagKey());
        flag.setFlagName(request.flagName());
        flag.setDescription(request.description());

        flagRepository.save(flag);
        flagRuleHandler.updateRule(id, request.flagRules());
    }

    public List<FlagResponse> fetchEnvironmentFlags(String environmentId){
        List<Flag> flagList = flagRepository.findByEnvironmentId(environmentId);
        if (flagList.isEmpty()) {
            return List.of();
        }

        return flagList.stream().map(
                flag -> {
                    FlagRuleHandler ruleHandler = ruleHandlerFactory.getHandler(flag.getFlagType());
                    RuleResponse rule = ruleHandler.getRule(flag.getId());
                    return new FlagResponse(
                            flag.getId(),
                            flag.getEnvironmentId(),
                            flag.getFlagKey(),
                            flag.getFlagName(),
                            flag.getDescription(),
                            flag.getFlagType(),
                            flag.getCreatedById(),
                            flag.getCreatedAt().toLocalDate().toString(),
                            rule
                    );
                }
        ).toList();
    }

    @Transactional
    public void deleteFlag(String id){
        Optional<Flag> flagOptional = flagRepository.findById(id);
        if(flagOptional.isEmpty()){
            throw new FlagNotFoundException("Flag doesn't exist");
        }

        Flag flag = flagOptional.get();
        String userId = authContext.getCurrentUserId();

        if(!flag.getCreatedById().equals(userId)){
            throw new ActionNotAllowedException("You are not allowed to delete this flag");
        }

        flagRepository.deleteById(id);
    }
}
