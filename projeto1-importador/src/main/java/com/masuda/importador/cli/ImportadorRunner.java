package com.masuda.importador.cli;


import com.masuda.importador.excecao.ArquivoInvalidoException;
import com.masuda.importador.service.ImportacaoService;
import com.masuda.importador.service.ResumoImportacao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;


@Component
public class ImportadorRunner implements ApplicationRunner, ExitCodeGenerator {

    private static final Logger log = LoggerFactory.getLogger(ImportadorRunner.class);
    private final ImportacaoService servico;

    public ImportadorRunner(ImportacaoService servico) {
        this.servico = servico;
    }

    private int codigoSaida = 0;

    @Override
    public int getExitCode() {
        return codigoSaida;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!args.containsOption("arquivo")) {
            System.err.println("Uso: java -jar importador.jar --arquivo=<caminho do CSV>");
            codigoSaida = 1;
            return;
        }

        Path caminho = Path.of(args.getOptionValues("arquivo").get(0));

        if (!Files.isRegularFile(caminho)) {
            System.err.println("Arquivo não encontrado: " + caminho.toAbsolutePath());
            codigoSaida = 1;
            return;
        }

        try {
            ResumoImportacao r = servico.importar(caminho);
            System.out.println("===== RESUMO DA IMPORTAÇÃO =====");
            System.out.println("Registros lidos ........ " + r.lidos());
            System.out.println("Rejeitados ............. " + r.rejeitados());
            System.out.println("Duplicados ignorados ... " + r.duplicados());
            System.out.println("Falhas de gravação ..... " + r.falhasDeGravacao());
            System.out.println("Inseridos .............. " + r.inseridos());
            System.out.println("Relatório de erros ..... "
                    + (r.relatorioErros() == null ? "nenhum erro" : r.relatorioErros()));
            System.out.println("Duração ................ " + r.duracao().toSeconds() + " s");
        } catch (ArquivoInvalidoException e) {
            log.error("Importação abortada: {}", e.getMessage());
            System.err.println("Arquivo inválido: " + e.getMessage());
            codigoSaida = 1;
        } catch (IOException | UncheckedIOException e) {
            log.error("Falha de leitura ou escrita", e);
            System.err.println("Erro de leitura/escrita: " + e.getMessage());
            codigoSaida = 1;
        }
    }
}