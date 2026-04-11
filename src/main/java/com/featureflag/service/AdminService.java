package com.featureflag.service;

import com.featureflag.dto.environmentdto.EnvironmentResponse;
import com.featureflag.dto.userdto.UserResponse;
import com.featureflag.model.Role;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.featureflag.model.APILogs;
import com.featureflag.repository.APILogRepository;
import com.featureflag.exception.ActionNotAllowedException;
import com.featureflag.exception.EnvironmentNotFoundException;
import com.featureflag.exception.UserNotFoundException;
import com.featureflag.model.Environment;
import com.featureflag.model.User;
import com.featureflag.repository.EnvironmentRepository;
import com.featureflag.repository.UserRepository;
import com.featureflag.security.AuthContext;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class AdminService {

    private final AuthContext authContext;
    private final UserRepository userRepository;
    private final EnvironmentRepository environmentRepository;
    private final APILogRepository apiLogRepository;

    @Value("${app.logs.default-days-range}")
    private int defaultDaysRange;


    private void checkAdminAccess(){
        String role = authContext.getCurrentUserRole();
        if(!role.equals(Role.SYSTEM_ADMIN.name())){
            throw new ActionNotAllowedException("You don't have access to this feature");
        }
    }


    public List<UserResponse> getAllUsers(){
        checkAdminAccess();
        List<User> users = userRepository.findByRole(Role.DEVELOPER_ADMIN);

        return users.stream().map(
                u -> new UserResponse(
                        u.getId(),
                        u.getEmail(),
                        u.getName(),
                        u.getCreatedAt().toString(),
                        u.getIsActive()
                )).toList();
    }


    public List<EnvironmentResponse> getAllEnvironments(){
        checkAdminAccess();
        List<Environment> environments = environmentRepository.findAll();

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

    public void blockUser(String userId){
        checkAdminAccess();

        Optional<User> userOptional = userRepository.findById(userId);
        if(userOptional.isEmpty()){
            throw new UserNotFoundException("User does not exist");
        }

        User user = userOptional.get();
        user.setIsActive(false);

        userRepository.save(user);
    }


    public void unblockUser(String userId){
        checkAdminAccess();

        Optional<User> userOptional = userRepository.findById(userId);
        if(userOptional.isEmpty()){
            throw new UserNotFoundException("User does not exist");
        }

        User user = userOptional.get();
        user.setIsActive(true);

        userRepository.save(user);
    }


    public void revokeEnvironmentAPIKey(String environmentId){
        checkAdminAccess();

        Optional<Environment> environmentOptional = environmentRepository.findById(environmentId);
        if(environmentOptional.isEmpty()){
            throw new EnvironmentNotFoundException("Environment does not exist");
        }

        Environment environment = environmentOptional.get();
        environment.setIsRevoked(true);

        environmentRepository.save(environment);
    }


    public void restoreEnvironmentAPIKey(String environmentId){
        checkAdminAccess();

        Optional<Environment> environmentOptional = environmentRepository.findById(environmentId);
        if(environmentOptional.isEmpty()){
            throw new EnvironmentNotFoundException("Environment does not exist");
        }

        Environment environment = environmentOptional.get();
        environment.setIsRevoked(false);

        environmentRepository.save(environment);
    }


    public List<APILogs> fetchAPILogs(String environmentId, String flagId, String ipAddress, Integer statusCode, LocalDateTime start, LocalDateTime end) {
        checkAdminAccess();

        if(start == null) start = LocalDateTime.now().minusDays(defaultDaysRange);
        if(end == null) end = LocalDateTime.now();

        return apiLogRepository.findDynamicLogs(environmentId, flagId, ipAddress, statusCode, start, end);
    }


    @Transactional
    public int deleteAPILogs(String environmentId, String flagId, String ipAddress, Integer statusCode, LocalDateTime start, LocalDateTime end) {
        checkAdminAccess();

        return apiLogRepository.deleteLogsDynamic(environmentId, flagId, ipAddress, statusCode, start, end);
    }
}
