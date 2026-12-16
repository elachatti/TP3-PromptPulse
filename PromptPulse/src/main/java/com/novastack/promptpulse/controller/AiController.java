package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.AiAskRequest;
import com.novastack.promptpulse.dto.AiAskResponse;
import com.novastack.promptpulse.service.AiAssistantService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;


@RestController                                                    // ← ajouté
public class AiController {

    private final AiAssistantService aiAssistantService;

    public AiController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/api/ai/ask")
    public AiAskResponse ask(@RequestBody AiAskRequest request) {
        if (request.question() == null || request.question().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question is required");
        }
        if (request.conversationId() == null || request.conversationId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "conversationId is required");
        }
        String answer = aiAssistantService.ask(request.question(), request.conversationId());
        return new AiAskResponse(request.conversationId(), request.question(), answer);}
    @GetMapping(value = "/api/ai/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam("question") String question,
                               @RequestParam("conversationId") String conversationId) {
        if (question.isBlank() || conversationId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question and conversationId are required");
        }
        return aiAssistantService.stream(question, conversationId);
    }
}