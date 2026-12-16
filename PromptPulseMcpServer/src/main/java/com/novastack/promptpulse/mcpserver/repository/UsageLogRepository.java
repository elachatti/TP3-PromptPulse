package com.novastack.promptpulse.mcpserver.repository;

import com.novastack.promptpulse.mcpserver.model.UsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsageLogRepository extends JpaRepository<UsageLog, Long> {

    @Query("""
            SELECT COALESCE(SUM(u.inputTokens + u.outputTokens), 0)
            FROM UsageLog u
            WHERE u.engineerId = :engineerId
              AND EXTRACT(YEAR FROM u.usedAt) = EXTRACT(YEAR FROM CURRENT_DATE)
              AND EXTRACT(MONTH FROM u.usedAt) = EXTRACT(MONTH FROM CURRENT_DATE)
            """)
    Long sumTokensForCurrentMonth(@Param("engineerId") Long engineerId);
}