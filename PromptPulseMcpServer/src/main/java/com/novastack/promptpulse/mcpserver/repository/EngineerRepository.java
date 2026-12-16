package com.novastack.promptpulse.mcpserver.repository;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EngineerRepository extends JpaRepository<Engineer, Long> {

    // Requête dérivée du nom de la méthode : WHERE LOWER(full_name) = LOWER(?)
    Optional<Engineer> findByFullNameIgnoreCase(String fullName);
}