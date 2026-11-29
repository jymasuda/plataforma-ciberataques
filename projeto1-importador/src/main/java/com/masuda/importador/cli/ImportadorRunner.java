package com.masuda.importador.cli;

import com.masuda.importador.csv.LeitorCsv;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class ImportadorRunner implements ApplicationRunner {

    private final LeitorCsv leitor = new LeitorCsv();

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
            long total = leitor.contar(caminho);
            System.out.println("Registros lidos: " + total);
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
        }
    }
}