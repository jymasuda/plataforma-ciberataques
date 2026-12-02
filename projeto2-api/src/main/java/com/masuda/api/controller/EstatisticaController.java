package com.masuda.api.controller;

import com.masuda.api.dto.EstatisticaTipoAtaqueResponse;
import com.masuda.api.service.EstatisticaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/estatisticas")
public class EstatisticaController {

    private final EstatisticaService service;

    public EstatisticaController(EstatisticaService service) {
        this.service = service;
    }

    @GetMapping("/tipos-ataque")
    public List<EstatisticaTipoAtaqueResponse> porTipoAtaque() {
        return service.porTipoAtaque();
    }
}