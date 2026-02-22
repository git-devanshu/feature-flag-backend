package com.featureflag.repository;

import com.featureflag.model.APILogs;
import org.springframework.data.jpa.repository.JpaRepository;

public interface APILogRepository extends JpaRepository<APILogs, Long>, APILogCustomRepository {}
