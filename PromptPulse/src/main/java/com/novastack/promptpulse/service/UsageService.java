package com.novastack.promptpulse.service;

import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.LlmModelRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.novastack.promptpulse.dto.UsageResponse;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class UsageService {

    private final UsageLogRepository usageLogRepository;
    private final EngineerRepository engineerRepository;
    private final LlmModelRepository llmModelRepository;

    public UsageService(UsageLogRepository usageLogRepository,
                        EngineerRepository engineerRepository,
                        LlmModelRepository llmModelRepository) {
        this.usageLogRepository = usageLogRepository;
        this.engineerRepository = engineerRepository;
        this.llmModelRepository = llmModelRepository;
    }

    @Transactional
    public UsageLog recordUsage(Long engineerId, Long modelId,
                                Integer inputTokens, Integer outputTokens, String purpose) {

        // 1. Champs obligatoires -> 400
        if (engineerId == null || modelId == null
                || inputTokens == null || outputTokens == null
                || purpose == null || purpose.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing required fields");
        }

        // 2. Tokens non négatifs -> 400
        if (inputTokens < 0 || outputTokens < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token quantities must not be negative");
        }

        // 3. L'ingénieur existe (sinon 404) et il est actif (sinon 400)
        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Engineer not found: " + engineerId));
        if (!engineer.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Engineer is not active");
        }

        // 4. Le modèle existe (sinon 404) et il est actif (sinon 400)
        LlmModel model = llmModelRepository.findById(modelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Model not found: " + modelId));
        if (!model.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model is not active");
        }

        // 5. Enregistrement
        UsageLog log = new UsageLog(engineer, model, inputTokens, outputTokens,
                purpose.trim(), LocalDateTime.now());
        return usageLogRepository.save(log);
    }
    @Transactional(readOnly = true)
    public List<UsageResponse> getAllUsages() {
        return usageLogRepository.findAll().stream()
                .map(UsageResponse::from)
                .toList();
    }
}