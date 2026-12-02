package com.masuda.api.dto;

public record EstatisticaTipoAtaqueResponse(
        String tipoAtaque,
        long total,
        double percentual,
        double mediaAnomalia) { }