package com.featureflag.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import com.featureflag.model.APILogs;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        parameters.put("start", start.withNano(0).format(formatter));
        parameters.put("end", end.withNano(0).format(formatter));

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

    @Modifying
    @Override
    public int deleteLogsDynamic(String environmentId, String flagId, String ipAddress, Integer statusCode, LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates are required for deletion.");
        }

        Map<String, Object> parameters = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        StringBuilder sql = new StringBuilder("DELETE FROM api_logs WHERE created_at BETWEEN :start AND :end");

        parameters.put("start", start.withNano(0).format(formatter));
        parameters.put("end", end.withNano(0).format(formatter));

        if (environmentId != null && !environmentId.isBlank()) {
            sql.append(" AND environment_id = :envId");
            parameters.put("envId", environmentId);
        }

        if (flagId != null && !flagId.isBlank()) {
            sql.append(" AND flag_id = :flagId");
            parameters.put("flagId", flagId);
        }

        if (ipAddress != null && !ipAddress.isBlank()) {
            sql.append(" AND ip_address = :ip");
            parameters.put("ip", ipAddress);
        }

        if (statusCode != null) {
            sql.append(" AND status_code = :status");
            parameters.put("status", statusCode);
        }

        Query query = entityManager.createNativeQuery(sql.toString());
        parameters.forEach(query::setParameter);

        return query.executeUpdate(); // returns number of deleted rows
    }

}
