package com.masuda.importador.service;

import com.masuda.importador.csv.LeitorCsv;
import com.masuda.importador.excecao.ImportacaoException;
import com.masuda.importador.model.AtaqueCibernetico;
import com.masuda.importador.relatorio.RelatorioErros;
import com.masuda.importador.repository.AtaqueRepository;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ImportacaoService {

    private static final Logger log = LoggerFactory.getLogger(ImportacaoService.class);
    private static final int TAMANHO_LOTE = 500;

    private final LeitorCsv leitor;
    private final ProcessadorRegistro processador;
    private final AtaqueRepository repository;
    private final TransactionTemplate transacao;
    private final Path diretorioRelatorios;

    public ImportacaoService(LeitorCsv leitor, ProcessadorRegistro processador,
                             AtaqueRepository repository, TransactionTemplate transacao,
                             @Value("${importador.relatorio.diretorio:relatorios}") String diretorio) {
        this.leitor = leitor;
        this.processador = processador;
        this.repository = repository;
        this.transacao = transacao;
        this.diretorioRelatorios = Path.of(diretorio);
    }

    public ResumoImportacao importar(Path arquivo) throws IOException {
        Instant inicio = Instant.now();
        log.info("Importação iniciada: {}", arquivo);

        try (RelatorioErros relatorio = new RelatorioErros(diretorioRelatorios)) {
            Set<String> existentes = new HashSet<>(repository.buscarTodosOsHashes());
            log.info("{} registros já existem no banco", existentes.size());
            Execucao exec = new Execucao(relatorio, existentes);

            leitor.ler(arquivo, registro -> {
                exec.lidos++;
                try {
                    AtaqueCibernetico ataque = processador.processar(registro);
                    if (exec.hashesConhecidos.add(ataque.getHashRegistro())) {
                        exec.lote.add(new Pendente(registro, ataque));
                    } else {
                        exec.duplicados++;
                        log.debug("Registro {} ignorado: já existe (hash repetido)",
                                registro.getRecordNumber());
                    }
                } catch (ImportacaoException e) {
                    exec.rejeitados++;
                    relatorio.registrar(registro.getRecordNumber(), e);
                    log.debug("Registro {} rejeitado: {}", registro.getRecordNumber(), e.getMessage());
                }
                if (exec.lote.size() >= TAMANHO_LOTE) {
                    gravarLote(exec);
                }
            });
            if (!exec.lote.isEmpty()) {
                gravarLote(exec);
            }

            ResumoImportacao resumo = new ResumoImportacao(exec.lidos, exec.rejeitados,
                    exec.duplicados, exec.falhasDeGravacao, exec.inseridos,
                    Duration.between(inicio, Instant.now()), relatorio.getCaminho());
            log.info("Importação concluída: {}", resumo);
            return resumo;
        }
    }

    private void gravarLote(Execucao exec) {
        List<Pendente> lote = new ArrayList<>(exec.lote);
        exec.lote.clear();

        try {
            transacao.executeWithoutResult(status ->
                    repository.saveAll(lote.stream().map(Pendente::ataque).toList()));
            exec.inseridos += lote.size();
        } catch (RuntimeException e) {
            log.warn("Lote de {} registros falhou ({}). Gravando um a um para isolar o problema.",
                    lote.size(), causaRaiz(e));
            gravarUmAUm(lote, exec);
        }
    }

    private void gravarUmAUm(List<Pendente> lote, Execucao exec) {
        for (Pendente pendente : lote) {
            try {
                AtaqueCibernetico novo = processador.processar(pendente.registro());
                transacao.executeWithoutResult(status -> repository.save(novo));
                exec.inseridos++;
            } catch (RuntimeException e) {
                exec.falhasDeGravacao++;
                exec.relatorio.registrarFalhaDeGravacao(
                        pendente.registro().getRecordNumber(), causaRaiz(e));
            }
        }
    }

    private static String causaRaiz(Throwable e) {
        String mensagem = NestedExceptionUtils.getMostSpecificCause(e).getMessage();
        return mensagem == null ? e.getClass().getSimpleName()
                : mensagem.replaceAll("\\s+", " ");
    }

    private record Pendente(CSVRecord registro, AtaqueCibernetico ataque) {
    }

    private static class Execucao {
        final RelatorioErros relatorio;
        final Set<String> hashesConhecidos;
        final List<Pendente> lote = new ArrayList<>(TAMANHO_LOTE);
        long lidos, rejeitados, duplicados, inseridos, falhasDeGravacao;

        Execucao(RelatorioErros relatorio, Set<String> hashesConhecidos) {
            this.relatorio = relatorio;
            this.hashesConhecidos = hashesConhecidos;
        }
    }
}
