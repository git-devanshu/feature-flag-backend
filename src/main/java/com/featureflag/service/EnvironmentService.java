package com.featureflag.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.featureflag.dto.environmentdto.*;
import com.featureflag.exception.EnvironmentNotFoundException;
import com.featureflag.model.Environment;
import com.featureflag.model.EnvironmentType;
import com.featureflag.repository.EnvironmentRepository;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class EnvironmentService {
    private final EnvironmentRepository environmentRepository;
    private static final SecureRandom secureRandom = new SecureRandom();

    // helper function
    private String generateEnvironmentAPIKey(){
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for(byte b : bytes){
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @Transactional
    public void createDefaultEnvironments(String projectId){
        String devAPIKey = generateEnvironmentAPIKey();
        Environment devEnvironment = Environment.builder()
                .id(UUID.randomUUID().toString())
                .projectId(projectId)
                .name(EnvironmentType.DEV)
                .apiKey(devAPIKey)
                .isRevoked(false)
                .build();

        String prodAPIKey = generateEnvironmentAPIKey();
        Environment prodEnvironment = Environment.builder()
                .id(UUID.randomUUID().toString())
                .projectId(projectId)
                .name(EnvironmentType.PROD)
                .apiKey(prodAPIKey)
                .isRevoked(false)
                .build();

        environmentRepository.save(devEnvironment);
        environmentRepository.save(prodEnvironment);
    }

    public List<EnvironmentResponse> getProjectEnvironments(String projectId){
        List<Environment> environments = environmentRepository.findByProjectId(projectId);

        return environments.stream().map(
                e -> new EnvironmentResponse(
                        e.getId(),
                        e.getProjectId(),
                        e.getName().toString(),
                        e.getApiKey(),
                        e.getIsRevoked(),
                        e.getCreatedAt().toLocalDate().toString()
                )).toList();
    }

    public EnvironmentResponse regenerateEnvironmentAPIKey(String id){
        Optional<Environment> environment = environmentRepository.findById(id);
        if(environment.isEmpty()){
            throw new EnvironmentNotFoundException("Environment not found in the project");
        }

        Environment env = environment.get();
        String newEnvAPIKey = generateEnvironmentAPIKey();
        env.setApiKey(newEnvAPIKey);

        environmentRepository.save(env);
        return new EnvironmentResponse(
                env.getId(),
                env.getProjectId(),
                env.getName().toString(),
                env.getApiKey(),
                env.getIsRevoked(),
                env.getCreatedAt().toLocalDate().toString()
        );
    }
}
