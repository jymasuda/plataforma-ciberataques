package com.masuda.api.repository;

import com.masuda.api.model.AtaqueCibernetico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AtaqueRepository extends JpaRepository<AtaqueCibernetico, Long>, JpaSpecificationExecutor<AtaqueCibernetico> {
    boolean existsByHashRegistro(String hash);

    @Query("""
       select a.tipoAtaque as tipoAtaque, count(a) as total, avg(a.pontuacaoAnomalia) as mediaAnomalia
       from AtaqueCibernetico a
       group by a.tipoAtaque
       order by count(a) desc
       """)
    List<EstatisticaTipo> estatisticasPorTipoAtaque();
}