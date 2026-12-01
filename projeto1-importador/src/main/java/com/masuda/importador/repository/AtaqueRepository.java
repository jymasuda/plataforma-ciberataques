package com.masuda.importador.repository;

import com.masuda.importador.model.AtaqueCibernetico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Set;

public interface AtaqueRepository extends JpaRepository<AtaqueCibernetico, Long> {
    @Query("select a.hashRegistro from AtaqueCibernetico a")
    Set<String> buscarTodosOsHashes();
}
