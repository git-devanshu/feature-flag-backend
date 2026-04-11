package com.featureflag.service;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;
import com.featureflag.model.APILogs;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
public class ApiLoggingInterceptor implements HandlerInterceptor {
    @Autowired
    private ApiLogService apiLogService;

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        Long start = (Long) request.getAttribute("logStartTime");
        if (start == null) start = System.currentTimeMillis();

        long responseTime = System.currentTimeMillis() - start;

        APILogs log = APILogs.builder()
                .environmentId(request.getAttribute("environmentId").toString())
                .flagId(request.getAttribute("flagId").toString())
                .apiKey(request.getAttribute("apiKey").toString())
                .endpoint(request.getRequestURI())
                .userContext(request.getAttribute("userContextJson").toString())
                .ipAddress(request.getAttribute("ipAddress").toString())
                .statusCode(response.getStatus())
                .responseTime((int) responseTime)
                .build();

        apiLogService.addAsyncLog(log);
    }
}
