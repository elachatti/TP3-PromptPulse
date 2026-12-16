package com.novastack.promptpulse.dto;

import com.novastack.promptpulse.model.UsageLog;

import java.time.LocalDateTime;

public record UsageResponse(
        Long id,
        String engineerName,
        String modelName,
        Integer inputTokens,
        Integer outputTokens,
        String purpose,
        LocalDateTime usedAt
) {
    public static UsageResponse from(UsageLog u) {
        return new UsageResponse(
                u.getId(),
                u.getEngineer().getFullName(),   // le nom, pas l'objet
                u.getModel().getModelName(),     // le nom, pas l'objet
                u.getInputTokens(),
                u.getOutputTokens(),
                u.getPurpose(),
                u.getUsedAt());
    }
}