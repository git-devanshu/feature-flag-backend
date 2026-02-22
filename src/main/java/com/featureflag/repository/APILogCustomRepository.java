package com.featureflag.repository;

import com.featureflag.model.APILogs;
import java.time.LocalDateTime;
import java.util.List;

public interface APILogCustomRepository {
    List<APILogs> findDynamicLogs(
            String environmentId,
            String flagId,
            String ipAddress,
            Integer statusCode,
            LocalDateTime start,
            LocalDateTime end
    );

    int deleteLogsDynamic(
            String environmentId,
            String flagId,
            String ipAddress,
            Integer statusCode,
            LocalDateTime start,
            LocalDateTime end
    );
}
