package com.masuda.api.model;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.UUID;

public record Relatorio(UUID id, StatusRelatorio status, LocalDateTime solicitadoEm,
                        LocalDateTime concluidoEm, Path arquivo, String mensagemErro) {

    public static Relatorio pendente(UUID id) {
        return new Relatorio(id, StatusRelatorio.PENDENTE, LocalDateTime.now(), null, null, null);
    }

    public Relatorio processando() {
        return new Relatorio(id, StatusRelatorio.PROCESSANDO, solicitadoEm, null, null, null);
    }

    public Relatorio concluido(Path arquivo) {
        return new Relatorio(id, StatusRelatorio.CONCLUIDO, solicitadoEm,
                LocalDateTime.now(), arquivo, null);
    }

    public Relatorio comErro(String mensagem) {
        return new Relatorio(id, StatusRelatorio.ERRO, solicitadoEm,
                LocalDateTime.now(), null, mensagem);
    }
}