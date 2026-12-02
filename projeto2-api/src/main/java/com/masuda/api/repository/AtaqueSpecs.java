package com.masuda.api.repository;

import com.masuda.api.dto.FiltroAtaque;
import com.masuda.api.model.AtaqueCibernetico;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;


public final class AtaqueSpecs {
    private AtaqueSpecs() { }

    public static Specification<AtaqueCibernetico> comFiltros(FiltroAtaque f) {
        return (root, query, cb) -> {
            var condicoes = new ArrayList<Predicate>();

            if (f.tipoAtaque() != null)
                condicoes.add(cb.equal(root.get("tipoAtaque"), f.tipoAtaque()));
            if (f.nivelSeveridade() != null)
                condicoes.add(cb.equal(root.get("nivelSeveridade"), f.nivelSeveridade()));
            if (f.protocolo() != null)
                condicoes.add(cb.equal(root.get("protocolo"), f.protocolo()));
            if (f.acaoTomada() != null)
                condicoes.add(cb.equal(root.get("acaoTomada"), f.acaoTomada()));
            if (f.ipOrigem() != null && !f.ipOrigem().isBlank())
                condicoes.add(cb.like(root.get("ipOrigem"), f.ipOrigem().trim() + "%"));
            if (f.de() != null)
                condicoes.add(cb.greaterThanOrEqualTo(root.get("timestamp"), f.de()));
            if (f.ate() != null)
                condicoes.add(cb.lessThanOrEqualTo(root.get("timestamp"), f.ate()));
            if (f.anomaliaMin() != null)
                condicoes.add(cb.greaterThanOrEqualTo(root.get("pontuacaoAnomalia"), f.anomaliaMin()));
            if (f.anomaliaMax() != null)
                condicoes.add(cb.lessThanOrEqualTo(root.get("pontuacaoAnomalia"), f.anomaliaMax()));


            return cb.and(condicoes.toArray(Predicate[]::new));   // sem condições = traz tudo
        };
    }
}