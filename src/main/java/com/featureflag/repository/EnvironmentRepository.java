package com.featureflag.repository;

import com.featureflag.model.Environment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnvironmentRepository extends JpaRepository<Environment, String> {
    List<Environment> findByProjectId(String projectId);
    Optional<Environment> findByApiKey(String apiKey);
}
