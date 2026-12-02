package com.masuda.api.service;

import com.masuda.api.dto.EstatisticaTipoAtaqueResponse;
import com.masuda.api.repository.AtaqueRepository;

import com.masuda.api.repository.EstatisticaTipo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EstatisticaService {

    private final AtaqueRepository repository;

    public EstatisticaService(AtaqueRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<EstatisticaTipoAtaqueResponse> porTipoAtaque() {
        List<EstatisticaTipo> grupos = repository.estatisticasPorTipoAtaque();

        long somaTotais = grupos.stream().mapToLong(EstatisticaTipo::getTotal).sum();

        return grupos.stream()
                .map(g -> new EstatisticaTipoAtaqueResponse(
                        g.getTipoAtaque().name(),
                        g.getTotal(),
                        arredondar(somaTotais == 0 ? 0 : g.getTotal() * 100.0 / somaTotais),
                        arredondar(g.getMediaAnomalia() == null ? 0 : g.getMediaAnomalia())))
                .toList();
    }

    private static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}