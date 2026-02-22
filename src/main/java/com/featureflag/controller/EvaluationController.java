package com.featureflag.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.featureflag.service.EvaluationService;
import com.featureflag.dto.evaluationdto.EvaluationResponse;
import com.featureflag.dto.evaluationdto.EvaluationRequest;
import jakarta.servlet.http.HttpServletRequest;
import com.featureflag.exception.ActionNotAllowedException;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/evaluate")
public class EvaluationController {
    private final EvaluationService evaluationService;

    @PostMapping
    public EvaluationResponse evaluate(@RequestHeader("X-API-KEY") String apiKey, @RequestBody EvaluationRequest request, HttpServletRequest rawRequest){
        if(apiKey.isEmpty()){
            throw new ActionNotAllowedException("Provide API key in the headers as X-API-KEY");
        }
        return evaluationService.evaluate(apiKey, request, rawRequest);
    }
}
