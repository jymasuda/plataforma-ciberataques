package com.masuda.importador.service;

import java.nio.file.Path;
import java.time.Duration;

public record ResumoImportacao(long lidos, long rejeitados, long duplicados,
                               long falhasDeGravacao, long inseridos,
                               Duration duracao, Path relatorioErros) {
}