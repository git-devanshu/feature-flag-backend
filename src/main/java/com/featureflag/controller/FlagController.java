package com.featureflag.controller;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.featureflag.dto.flagdto.FlagRequest;
import com.featureflag.dto.flagdto.FlagResponse;
import com.featureflag.dto.CommonResponse;
import com.featureflag.service.FlagService;
import org.springframework.http.ResponseEntity;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/flags")
public class FlagController {
    private final FlagService flagService;

    @PostMapping("")
    public ResponseEntity<CommonResponse> createFlag(@RequestBody @Valid FlagRequest request){
        flagService.createFlag(request);
        return ResponseEntity.status(201).body(new CommonResponse("Flag created successfully", LocalDateTime.now()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommonResponse> updateFlag(@PathVariable String id, @RequestBody @Valid FlagRequest request){
        flagService.updateFlag(id, request);
        return ResponseEntity.status(200).body(new CommonResponse("Flag updated successfully", LocalDateTime.now()));
    }

    @GetMapping("/{environmentId}")
    public ResponseEntity<List<FlagResponse>> fetchEnvironmentFlags(@PathVariable String environmentId){
        List<FlagResponse> response = flagService.fetchEnvironmentFlags(environmentId);
        return ResponseEntity.status(200).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResponse> deleteFlag(@PathVariable String id){
        flagService.deleteFlag(id);
        return ResponseEntity.status(200).body(new CommonResponse("Flag deleted successfully", LocalDateTime.now()));
    }
}
