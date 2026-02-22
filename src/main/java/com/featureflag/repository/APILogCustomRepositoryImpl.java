package com.featureflag.repository;

import org.springframework.stereotype.Repository;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import com.featureflag.model.APILogs;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


// read heavy operations requiring db indexes and multiple parameters in where clause, so native sql is used
@Repository
public class APILogCustomRepositoryImpl implements APILogCustomRepository{

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<APILogs> findDynamicLogs(String environmentId, String flagId, String ipAddress, Integer statusCode, LocalDateTime start, LocalDateTime end) {
        HashMap<String, Object> parameters = new HashMap<>();

        parameters.put("start", start);
        parameters.put("end", end);

        StringBuilder sql = new StringBuilder("SELECT * FROM api_logs WHERE created_at BETWEEN :start AND :end");

        if(environmentId != null){
            sql.append(" AND environment_id = :environmentId");
            parameters.put("environmentId", environmentId);
        }

        if(flagId != null){
            sql.append(" AND flag_id = :flagId");
            parameters.put("flagId", flagId);
        }

        if(ipAddress != null){
            sql.append(" AND ip_address = :ipAddress");
            parameters.put("ipAddress", ipAddress);
        }

        if(statusCode != null){
            sql.append(" AND status_code = :statusCode");
            parameters.put("statusCode", statusCode);
        }

        sql.append(" ORDER BY created_at DESC");

        Query query = entityManager.createNativeQuery(sql.toString(), APILogs.class);
        parameters.forEach(query::setParameter);

        List<APILogs> results = query.getResultList();
        return results;
    }


    @Override
    public int deleteLogsDynamic(String environmentId, String flagId, String ipAddress, Integer statusCode, LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates are required for deletion.");
        }

        StringBuilder sql = new StringBuilder("DELETE FROM api_logs WHERE created_at BETWEEN :start AND :end");

        Map<String, Object> params = new HashMap<>();
        params.put("start", start);
        params.put("end", end);

        if (environmentId != null && !environmentId.isBlank()) {
            sql.append(" AND environment_id = :envId");
            params.put("envId", environmentId);
        }

        if (flagId != null && !flagId.isBlank()) {
            sql.append(" AND flag_id = :flagId");
            params.put("flagId", flagId);
        }

        if (ipAddress != null && !ipAddress.isBlank()) {
            sql.append(" AND ip_address = :ip");
            params.put("ip", ipAddress);
        }

        if (statusCode != null) {
            sql.append(" AND status_code = :status");
            params.put("status", statusCode);
        }

        Query query = entityManager.createNativeQuery(sql.toString());
        params.forEach(query::setParameter);

        return query.executeUpdate(); // returns number of deleted rows
    }

}
