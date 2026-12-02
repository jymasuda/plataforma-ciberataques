package com.masuda.api.service;

import com.masuda.api.exception.ConflitoException;
import com.masuda.api.exception.RecursoNaoEncontradoException;
import com.masuda.api.model.Relatorio;
import com.masuda.api.model.StatusRelatorio;
import com.masuda.api.repository.AtaqueRepository;
import com.masuda.api.repository.EstatisticaTipo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

@Service
public class RelatorioService {

    private static final Logger log = LoggerFactory.getLogger(RelatorioService.class);

    private final Map<UUID, Relatorio> relatorios = new ConcurrentHashMap<>();
    private final ExecutorService executor;
    private final AtaqueRepository repository;
    private final Path diretorio;

    public RelatorioService(ExecutorService executor, AtaqueRepository repository,
                            @Value("${app.relatorios.diretorio:relatorios-gerados}") String diretorio) {
        this.executor = executor;
        this.repository = repository;
        this.diretorio = Path.of(diretorio);
    }

    public Relatorio solicitar() {
        UUID id = UUID.randomUUID();
        Relatorio pendente = Relatorio.pendente(id);
        relatorios.put(id, pendente);

        CompletableFuture
                .supplyAsync(() -> gerar(id), executor)              // outra thread
                .thenAccept(pronto -> relatorios.put(id, pronto))    // sucesso
                .exceptionally(ex -> {                               // falha
                    log.error("Falha ao gerar o relatório {}", id, ex);
                    relatorios.computeIfPresent(id,
                            (k, atual) -> atual.comErro("Falha ao gerar o relatório."));
                    return null;
                });

        return pendente;                                             // devolve na hora
    }

    public Relatorio buscar(UUID id) {
        Relatorio r = relatorios.get(id);
        if (r == null) {
            throw new RecursoNaoEncontradoException("Relatório com ID " + id + " não encontrado.");
        }
        return r;
    }

    public Path arquivoPronto(UUID id) {
        Relatorio r = buscar(id);
        if (r.status() != StatusRelatorio.CONCLUIDO) {
            throw new ConflitoException("O relatório ainda não está pronto.");
        }
        return r.arquivo();
    }

    private Relatorio gerar(UUID id) {
        Relatorio atual = relatorios.computeIfPresent(id, (k, r) -> r.processando());
        try {
            Files.createDirectories(diretorio);
            Path arquivo = diretorio.resolve("relatorio-" + id + ".csv");
            Files.writeString(arquivo, montarConteudo(), StandardCharsets.UTF_8);
            return atual.concluido(arquivo);
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao gravar o relatório", e);
        }
    }

    private String montarConteudo() {
        StringBuilder sb = new StringBuilder("secao;chave;valor\n");
        sb.append("resumo;total_registros;").append(repository.count()).append('\n');
        sb.append("resumo;primeiro_registro;").append(repository.primeiraData()).append('\n');
        sb.append("resumo;ultimo_registro;").append(repository.ultimaData()).append('\n');

        for (EstatisticaTipo g : repository.estatisticasPorTipoAtaque()) {
            sb.append("tipo_ataque;").append(g.getTipoAtaque()).append(';')
                    .append(g.getTotal()).append('\n');
        }
        adicionar(sb, "severidade", repository.contagemPorSeveridade());
        adicionar(sb, "acao_tomada", repository.contagemPorAcao());
        adicionar(sb, "top_ip_origem", repository.ipsMaisFrequentes(PageRequest.of(0, 10)));
        return sb.toString();
    }

    private static void adicionar(StringBuilder sb, String secao, List<Object[]> linhas) {
        for (Object[] linha : linhas) {
            sb.append(secao).append(';').append(linha[0]).append(';')
                    .append(linha[1]).append('\n');
        }
    }
}