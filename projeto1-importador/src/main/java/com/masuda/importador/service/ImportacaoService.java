package com.masuda.importador.service;

import com.masuda.importador.csv.LeitorCsv;
import com.masuda.importador.excecao.ImportacaoException;
import com.masuda.importador.model.AtaqueCibernetico;
import com.masuda.importador.repository.AtaqueRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ImportacaoService {

    private static final Logger log = LoggerFactory.getLogger(ImportacaoService.class);
    private static final int TAMANHO_LOTE = 500;

    private final LeitorCsv leitor;
    private final ProcessadorRegistro processador;
    private final AtaqueRepository repository;
    private final EntityManager entityManager;

    public ImportacaoService(LeitorCsv leitor, ProcessadorRegistro processador,
                             AtaqueRepository repository, EntityManager entityManager) {
        this.leitor = leitor;
        this.processador = processador;
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Transactional
    public ResumoImportacao importar(Path arquivo) throws IOException {
        Instant inicio = Instant.now();
        AtomicLong lidos = new AtomicLong();
        AtomicLong rejeitados = new AtomicLong();
        AtomicLong inseridos = new AtomicLong();
        List<AtaqueCibernetico> lote = new ArrayList<>(TAMANHO_LOTE);

        leitor.ler(arquivo, registro -> {
            lidos.incrementAndGet();
            try {
                lote.add(processador.processar(registro));
            } catch (ImportacaoException e) {
                rejeitados.incrementAndGet();
                log.debug("Registro {} rejeitado: {}", registro.getRecordNumber(), e.getMessage());
            }
            if (lote.size() >= TAMANHO_LOTE) {
                inseridos.addAndGet(gravarLote(lote));
            }
        });

        if (!lote.isEmpty()) {
            inseridos.addAndGet(gravarLote(lote));
        }

        return new ResumoImportacao(lidos.get(), rejeitados.get(), inseridos.get(),
                Duration.between(inicio, Instant.now()));
    }

    private int gravarLote(List<AtaqueCibernetico> lote) {
        int quantidade = lote.size();
        repository.saveAll(lote);
        entityManager.flush();
        entityManager.clear();
        lote.clear();
        return quantidade;
    }
}
