package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.service.UsageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
//for the request (post)
import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.model.UsageLog;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

@RestController
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @GetMapping("/api/usages")
    public List<UsageResponse> getAllUsages() {
        return usageService.getAllUsages();
    }
    @PostMapping("/api/usages")
    public ResponseEntity<UsageResponse> recordUsage(@RequestBody UsageRequest request) {
        UsageLog saved = usageService.recordUsage(
                request.engineerId(),
                request.modelId(),
                request.inputTokens(),
                request.outputTokens(),
                request.purpose());

        return ResponseEntity
                .status(HttpStatus.CREATED)          // 201 au lieu de 200
                .body(UsageResponse.from(saved));    // l'enregistrement sauvegardé
    }
}