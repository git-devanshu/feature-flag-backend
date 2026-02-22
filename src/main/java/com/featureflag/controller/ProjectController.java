package com.featureflag.controller;

import com.featureflag.dto.CommonResponse;
import com.featureflag.dto.projectdto.ProjectRequest;
import com.featureflag.dto.projectdto.ProjectResponse;
import com.featureflag.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/projects")
public class ProjectController {
    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@RequestBody @Valid ProjectRequest request){
        ProjectResponse response = projectService.createProject(request);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getUserProjects(){
        List<ProjectResponse> response = projectService.getProjectsByUser();
        return ResponseEntity.status(200).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable String id, @RequestBody @Valid ProjectRequest request){
        ProjectResponse response = projectService.updateProject(id, request);
        return ResponseEntity.status(200).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResponse> deleteProject(@PathVariable String id){
        projectService.deleteProject(id);
        return ResponseEntity.status(200).body(new CommonResponse("Project deleted successfully", LocalDateTime.now()));
    }
}
