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
            if (f.de() != null)
                condicoes.add(cb.greaterThanOrEqualTo(root.get("timestamp"), f.de()));
            if (f.ate() != null)
                condicoes.add(cb.lessThanOrEqualTo(root.get("timestamp"), f.ate()));
            if (f.anomaliaMin() != null)
                condicoes.add(cb.greaterThanOrEqualTo(root.get("pontuacaoAnomalia"), f.anomaliaMin()));
            // ... demais filtros ...

            return cb.and(condicoes.toArray(Predicate[]::new));   // sem condições = traz tudo
        };
    }
}