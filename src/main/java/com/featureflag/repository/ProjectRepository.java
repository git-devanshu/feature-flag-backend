package com.featureflag.repository;

import com.featureflag.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, String> {
    List<Project> findByCreatedByIdOrderByCreatedAtDesc(String createdById);
}
