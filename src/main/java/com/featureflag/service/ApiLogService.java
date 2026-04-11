package com.featureflag.service;

import com.featureflag.model.APILogs;
import com.featureflag.repository.APILogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


@Service
public class ApiLogService {
    @Autowired
    private APILogRepository apiLogRepository;

    @Async
    public void addAsyncLog(APILogs log) {
        try{
            apiLogRepository.save(log);
        }
        catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
