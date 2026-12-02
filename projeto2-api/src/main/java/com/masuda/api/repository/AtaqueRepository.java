package com.masuda.api.repository;

import com.masuda.api.model.AtaqueCibernetico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtaqueRepository extends JpaRepository<AtaqueCibernetico, Long> {
    boolean existsByHashRegistro(String hash);
}