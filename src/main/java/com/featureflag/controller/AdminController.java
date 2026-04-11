package com.featureflag.controller;

import com.featureflag.dto.environmentdto.EnvironmentResponse;
import com.featureflag.dto.userdto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import com.featureflag.dto.CommonResponse;
import com.featureflag.service.AdminService;
import org.springframework.http.ResponseEntity;
import com.featureflag.model.APILogs;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/user-list")
    public ResponseEntity<List<UserResponse>> fetchUserList(){
        List<UserResponse> responseList = adminService.getAllUsers();
        return ResponseEntity.status(200).body(responseList);
    }

    @GetMapping("/environment-list")
    public ResponseEntity<List<EnvironmentResponse>> fetchEnvironmentList(){
        List<EnvironmentResponse> responseList = adminService.getAllEnvironments();
        return ResponseEntity.status(200).body(responseList);
    }

    @GetMapping("/block-user/{userId}")
    public ResponseEntity<CommonResponse> blockUser(@PathVariable String userId){
        adminService.blockUser(userId);
        return ResponseEntity.status(200).body(new CommonResponse("User blocked successfully", LocalDateTime.now()));
    }

    @GetMapping("/unblock-user/{userId}")
    public ResponseEntity<CommonResponse> unblockUser(@PathVariable String userId){
        adminService.unblockUser(userId);
        return ResponseEntity.status(200).body(new CommonResponse("User unblocked successfully", LocalDateTime.now()));
    }

    @GetMapping("/revoke-api-key/{environmentId}")
    public ResponseEntity<CommonResponse> revokeEnvironmentAPIKey(@PathVariable String environmentId){
        adminService.revokeEnvironmentAPIKey(environmentId);
        return ResponseEntity.status(200).body(new CommonResponse("Environment API key revoked", LocalDateTime.now()));
    }

    @GetMapping("/restore-api-key/{environmentId}")
    public ResponseEntity<CommonResponse> restoreEnvironmentAPIKey(@PathVariable String environmentId){
        adminService.restoreEnvironmentAPIKey(environmentId);
        return ResponseEntity.status(200).body(new CommonResponse("Environment API key restored", LocalDateTime.now()));
    }

    @GetMapping("/logs")
    public List<APILogs> fetchLogs(
            @RequestParam(required = false) String environmentId,
            @RequestParam(required = false) String flagId,
            @RequestParam(required = false) String ipAddress,
            @RequestParam(required = false) Integer statusCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ){
        return adminService.fetchAPILogs(environmentId, flagId, ipAddress, statusCode, start, end);
    }

    @DeleteMapping("/logs")
    public ResponseEntity<CommonResponse> deleteLogs(
            @RequestParam(required = false) String environmentId,
            @RequestParam(required = false) String flagId,
            @RequestParam(required = false) String ipAddress,
            @RequestParam(required = false) Integer statusCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ){
        int deletedLogsCount = adminService.deleteAPILogs(environmentId, flagId, ipAddress, statusCode, start, end);

        return ResponseEntity.status(200).body(new CommonResponse(deletedLogsCount + " logs deleted successfully", LocalDateTime.now()));
    }
}
