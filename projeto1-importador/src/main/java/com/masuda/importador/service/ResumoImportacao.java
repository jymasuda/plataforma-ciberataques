package com.masuda.importador.service;

import java.time.Duration;

public record ResumoImportacao(long lidos, long rejeitados, long inseridos, Duration duracao) { }