package com.novastack.promptpulse.mcpserver.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
@Entity
@Table(name = "usage_logs")
public class UsageLog {

    @Id
    private Long id;

    // Juste la valeur de la clé étrangère, sans relation @ManyToOne
    @Column(name = "engineer_id")
    private Long engineerId;

    @Column(name = "input_tokens")
    private Integer inputTokens;

    @Column(name = "output_tokens")
    private Integer outputTokens;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    protected UsageLog() {
    }
}