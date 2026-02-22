package com.featureflag.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.featureflag.dto.projectdto.*;
import com.featureflag.exception.ActionNotAllowedException;
import com.featureflag.exception.ProjectNotFoundException;
import com.featureflag.model.Project;
import com.featureflag.repository.ProjectRepository;
import com.featureflag.security.AuthContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final AuthContext authContext;
    private final EnvironmentService environmentService;

    @Transactional
    public ProjectResponse createProject(ProjectRequest request){
        String userId = authContext.getCurrentUserId();
        String projectId = UUID.randomUUID().toString();

        Project project = Project.builder()
                .id(projectId)
                .name(request.name())
                .description(request.description())
                .createdById(userId)
                .build();

        projectRepository.save(project);
        environmentService.createDefaultEnvironments(projectId);

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getCreatedById(),
                LocalDateTime.now().toLocalDate().toString()
        );
    }

    public List<ProjectResponse> getProjectsByUser() {
        String userId = authContext.getCurrentUserId();
        List<Project> projectList = projectRepository.findByCreatedByIdOrderByCreatedAtDesc(userId);

        return projectList.stream().map(
                p -> new ProjectResponse(
                        p.getId(),
                        p.getName(),
                        p.getDescription(),
                        p.getCreatedById(),
                        p.getCreatedAt().toLocalDate().toString()
                )).toList();
    }

    public ProjectResponse updateProject(String id, ProjectRequest request) {
        Optional<Project> project = projectRepository.findById(id);
        if(project.isEmpty()){
            throw new ProjectNotFoundException("Project not found");
        }

        String userId = authContext.getCurrentUserId();
        Project updatedProject = project.get();
        if(!updatedProject.getCreatedById().equals(userId)){
            throw new ActionNotAllowedException("You are not allowed to edit this project");
        }

        updatedProject.setName(request.name());
        updatedProject.setDescription(request.description());
        projectRepository.save(updatedProject);

        return new ProjectResponse(
                updatedProject.getId(),
                updatedProject.getName(),
                updatedProject.getDescription(),
                updatedProject.getCreatedById(),
                updatedProject.getCreatedAt().toLocalDate().toString()
        );
    }

    public void deleteProject(String id) {
        Optional<Project> project = projectRepository.findById(id);
        if(project.isEmpty()){
            throw new ProjectNotFoundException("Project not found");
        }

        String userId = authContext.getCurrentUserId();
        Project projectToBeDeleted = project.get();

        if(!projectToBeDeleted.getCreatedById().equals(userId)){
            throw new ActionNotAllowedException("You are not allowed to delete this project");
        }

        projectRepository.deleteById(id);
        // this delete is cascaded downwards and all its environments, their flags and their rules are deleted automatically.
    }
}
