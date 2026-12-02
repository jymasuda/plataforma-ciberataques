package com.masuda.api.repository;

import com.masuda.api.model.AtaqueCibernetico;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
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

    @Query("select a.nivelSeveridade, count(a) from AtaqueCibernetico a "
            + "group by a.nivelSeveridade order by count(a) desc")
    List<Object[]> contagemPorSeveridade();

    @Query("select a.acaoTomada, count(a) from AtaqueCibernetico a "
            + "group by a.acaoTomada order by count(a) desc")
    List<Object[]> contagemPorAcao();

    @Query("select a.ipOrigem, count(a) from AtaqueCibernetico a "
            + "group by a.ipOrigem order by count(a) desc")
    List<Object[]> ipsMaisFrequentes(Pageable pageable);

    @Query("select min(a.timestamp) from AtaqueCibernetico a")
    LocalDateTime primeiraData();

    @Query("select max(a.timestamp) from AtaqueCibernetico a")
    LocalDateTime ultimaData();
}