package com.masuda.api.dto;

import com.masuda.api.model.Relatorio;
import com.masuda.api.model.StatusRelatorio;

import java.time.LocalDateTime;
import java.util.UUID;

public record RelatorioResponse(UUID id, StatusRelatorio status, LocalDateTime solicitadoEm,
                                LocalDateTime concluidoEm, String mensagemErro) {

    public static RelatorioResponse de(Relatorio r) {
        return new RelatorioResponse(r.id(), r.status(), r.solicitadoEm(),
                r.concluidoEm(), r.mensagemErro());
    }
}