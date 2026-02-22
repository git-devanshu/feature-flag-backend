package com.featureflag.service;

import com.featureflag.exception.ActionNotAllowedException;
import com.featureflag.exception.InvalidCredentialsException;
import com.featureflag.exception.UserAlreadyExistsException;
import com.featureflag.exception.UserNotFoundException;
import com.featureflag.model.Role;
import com.featureflag.model.User;
import com.featureflag.dto.authdto.*;
import com.featureflag.repository.UserRepository;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTService jwtService;

    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("User already exists");
        }

        User user = User.builder()
                .id(UUID.randomUUID().toString())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .name(request.name())
                .role(Role.DEVELOPER_ADMIN) // default role
                .isActive(true)
                .build();

        userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        Optional<User> optionalUser = userRepository.findByEmail(request.email());
        if (optionalUser.isEmpty()) {
            throw new UserNotFoundException("user not found");
        }
        User user = optionalUser.get();

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("password is invalid");
        }

        if (!user.getIsActive()){
            throw new ActionNotAllowedException("Your account is blocked by System Admin");
        }

        String token = jwtService.generateToken(user.getId(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name(), user.getName());
    }
}
