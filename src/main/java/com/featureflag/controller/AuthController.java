package com.featureflag.controller;

import com.featureflag.dto.CommonResponse;
import com.featureflag.dto.authdto.*;
import com.featureflag.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<CommonResponse> register(@Valid @RequestBody RegisterRequest request){
        authService.register(request);
        CommonResponse response = new CommonResponse("User registered successfully", LocalDateTime.now());
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
        LoginResponse response = authService.login(request);
        return ResponseEntity.status(200).body(response);
    }
}
