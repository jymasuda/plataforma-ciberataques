package com.masuda.api.repository;

import com.masuda.api.model.AtaqueCibernetico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AtaqueRepository extends JpaRepository<AtaqueCibernetico, Long>, JpaSpecificationExecutor<AtaqueCibernetico> {
    boolean existsByHashRegistro(String hash);
}