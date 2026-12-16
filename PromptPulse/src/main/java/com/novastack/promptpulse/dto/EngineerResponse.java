package com.novastack.promptpulse.dto;

import com.novastack.promptpulse.model.Engineer;

public record EngineerResponse(
        Long id,
        String fullName,
        String team,
        Integer monthlyTokenLimit,
        boolean active
) {
    // Convertit une entité en DTO
    public static EngineerResponse from(Engineer e) {
        return new EngineerResponse(e.getId(), e.getFullName(), e.getTeam(),
                e.getMonthlyTokenLimit(), e.isActive());
    }
}