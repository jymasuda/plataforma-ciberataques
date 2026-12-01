package com.masuda.importador.cli;


import com.masuda.importador.excecao.ArquivoInvalidoException;
import com.masuda.importador.service.ImportacaoService;
import com.masuda.importador.service.ResumoImportacao;
import com.masuda.importador.validacao.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class ImportadorRunner implements ApplicationRunner {

    private final ImportacaoService servico;

    public ImportadorRunner(ImportacaoService servico) {
        this.servico = servico;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!args.containsOption("arquivo")) {
            System.err.println("Uso: java -jar importador.jar --arquivo=<caminho do CSV>");
            return;
        }

        Path caminho = Path.of(args.getOptionValues("arquivo").get(0));

        if (!Files.isRegularFile(caminho)) {
            System.err.println("Arquivo não encontrado: " + caminho.toAbsolutePath());
            return;
        }

        try {
            ResumoImportacao resumo = servico.importar(caminho);
            System.out.println("Lidos: " + resumo.lidos()
                    + " | Rejeitados: " + resumo.rejeitados()
                    + " | Inseridos: " + resumo.inseridos()
                    + " | Duração: " + resumo.duracao().toSeconds() + "s");
        } catch (ArquivoInvalidoException e) {
            System.err.println("Arquivo inválido: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
        }
    }
}