package com.masuda.api.dto;

import com.masuda.api.model.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public record FiltroAtaque(
        TipoAtaque tipoAtaque,
        NivelSeveridade nivelSeveridade,
        Protocolo protocolo,
        AcaoTomada acaoTomada,
        String ipOrigem,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime de,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime ate,
        Double anomaliaMin,
        Double anomaliaMax) { }