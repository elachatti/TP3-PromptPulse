package com.novastack.promptpulse.dto;

import com.novastack.promptpulse.model.LlmModel;

public record ModelResponse(
        Long id,
        String provider,
        String modelName,
        boolean active
) {
    public static ModelResponse from(LlmModel m) {
        return new ModelResponse(m.getId(), m.getProvider(), m.getModelName(), m.isActive());
    }
}