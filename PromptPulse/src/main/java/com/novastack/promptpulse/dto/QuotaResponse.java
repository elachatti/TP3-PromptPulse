package com.novastack.promptpulse.dto;

public record QuotaResponse(
        Long engineerId,
        String fullName,
        long monthlyTokenLimit,
        long consumedTokens,
        long remainingTokens,
        double usagePercentage,
        String status
) {
}
