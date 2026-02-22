package com.featureflag.exception;

import com.featureflag.dto.CommonResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    private void logException(Exception e){
        if(activeProfile.equals("dev")){
            System.out.println("\n" + Instant.now() + " [" + e.getClass() + "] " + e.getMessage());
        }
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<CommonResponse> handleInvalidCredentials(InvalidCredentialsException e){
        logException(e);
        CommonResponse response = new CommonResponse(e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(400).body(response);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<CommonResponse> handleUserAlreadyExists(UserAlreadyExistsException e){
        logException(e);
        CommonResponse response = new CommonResponse(e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(409).body(response);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<CommonResponse> handleUserNotFound(UserNotFoundException e){
        logException(e);
        CommonResponse response = new CommonResponse(e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(404).body(response);
    }

    @ExceptionHandler(ProjectNotFoundException.class)
    public ResponseEntity<CommonResponse> handleProjectNotFound(ProjectNotFoundException e){
        logException(e);
        CommonResponse response = new CommonResponse(e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(404).body(response);
    }

    @ExceptionHandler(EnvironmentNotFoundException.class)
    public ResponseEntity<CommonResponse> handleEnvironmentNotFound(EnvironmentNotFoundException e){
        logException(e);
        CommonResponse response = new CommonResponse(e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(404).body(response);
    }

    @ExceptionHandler(FlagNotFoundException.class)
    public ResponseEntity<CommonResponse> handleFlagNotFound(FlagNotFoundException e){
        logException(e);
        CommonResponse response = new CommonResponse(e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(404).body(response);
    }

    @ExceptionHandler(FlagEvaluationException.class)
    public ResponseEntity<CommonResponse> handleFlagEvaluationError(FlagEvaluationException e){
        logException(e);
        CommonResponse response = new CommonResponse(e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(400).body(response);
    }

    @ExceptionHandler(ActionNotAllowedException.class)
    public ResponseEntity<CommonResponse> handleActionNotAllowed(ActionNotAllowedException e){
        logException(e);
        CommonResponse response = new CommonResponse(e.getMessage(), LocalDateTime.now());
        return ResponseEntity.status(403).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponse> handleGeneral(Exception e){
        logException(e);
        CommonResponse response = new CommonResponse("something went wrong", LocalDateTime.now());
        return ResponseEntity.status(500).body(response);
    }
}
