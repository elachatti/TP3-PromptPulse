package com.novastack.promptpulse.dto;

public record AiAskResponse(
        String conversationId,
        String question,
        String answer
) {
}
