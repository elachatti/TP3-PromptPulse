package com.novastack.promptpulse.mcpserver.tools;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;
import org.springframework.stereotype.Component;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;

import java.util.Optional;

@Component
public class MonthlyUsageTools {

    // TODO (Lab 3):
    // Implement getMonthlyUsage using Spring Data JPA.
    // Expose the method as an MCP tool.
    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository,
                             UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }
    @McpTool(name = "getMonthlyUsage",
            description = "Returns the current month's AI token usage of a NovaStack engineer: "
                    + "consumed tokens, monthly quota, remaining tokens and status. "
                    + "Use it for any question about an engineer's token usage or quota.")
    public String getMonthlyUsage(
            @McpToolParam(description = "Full name of the engineer, e.g. Nour Ben Salem",
                    required = true) String fullName) {

        Optional<Engineer> found = engineerRepository.findByFullNameIgnoreCase(fullName.trim());
        if (found.isEmpty()) {
            return "No engineer named '" + fullName + "' was found.";
        }

        Engineer engineer = found.get();
        long quota = engineer.getMonthlyTokenLimit();
        long consumed = usageLogRepository.sumTokensForCurrentMonth(engineer.getId());
        long remaining = Math.max(0, quota - consumed);
        double percentage = consumed * 100.0 / quota;

        String status = percentage >= 100 ? "Quota reached"
                : percentage >= 80  ? "Near limit"
                : "Normal";

        return String.format(
                "Engineer: %s | Consumed tokens: %d | Monthly quota: %d | Remaining tokens: %d | Usage: %.1f%% | Status: %s",
                engineer.getFullName(), consumed, quota, remaining, percentage, status);
    }
}