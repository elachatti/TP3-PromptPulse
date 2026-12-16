package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;
    public EngineerService(EngineerRepository engineerRepository,
                           UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional(readOnly = true)
    public List<EngineerResponse> getAllEngineers() {
        return engineerRepository.findAll()      // List<Engineer>
                .stream()
                .map(EngineerResponse::from)     // Engineer -> EngineerResponse
                .toList();
    }
    @Transactional(readOnly = true)
    public QuotaResponse getEngineerQuota(Long id) {
        Engineer engineer = engineerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Engineer not found: " + id));

        long limit = engineer.getMonthlyTokenLimit();
        long consumed = usageLogRepository.sumTokensForCurrentMonth(id);  // ta @Query de l'étape 2.6
        long remaining = Math.max(0, limit - consumed);                   // jamais négatif
        double percentage = consumed * 100.0 / limit;
        percentage = Math.round(percentage * 100.0) / 100.0;
        String status;
        if (percentage >= 100) {
            status = "Quota reached";
        } else if (percentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }
        return new QuotaResponse(engineer.getId(), engineer.getFullName(),
                limit, consumed, remaining, percentage, status);
    }
}