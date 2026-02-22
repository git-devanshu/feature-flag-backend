package com.featureflag.controller;

import com.featureflag.dto.environmentdto.EnvironmentResponse;
import com.featureflag.service.EnvironmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/environments")
public class EnvironmentController {
    private final EnvironmentService environmentService;

    @GetMapping("/all/{projectId}")
    public ResponseEntity<List<EnvironmentResponse>> getProjectEnvironments(@PathVariable String projectId){
        List<EnvironmentResponse> response = environmentService.getProjectEnvironments(projectId);
        return ResponseEntity.status(200).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EnvironmentResponse> regenerateEnvironmentAPIKey(@PathVariable String id){
        EnvironmentResponse response = environmentService.regenerateEnvironmentAPIKey(id);
        return ResponseEntity.status(200).body(response);
    }
}
