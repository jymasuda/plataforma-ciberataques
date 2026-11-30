package com.masuda.importador.cli;

import com.masuda.importador.csv.ConversorAtaque;
import com.masuda.importador.csv.LeitorCsv;
import com.masuda.importador.excecao.ArquivoInvalidoException;
import com.masuda.importador.excecao.ImportacaoException;
import com.masuda.importador.excecao.RegistroInvalidoException;
import com.masuda.importador.model.AtaqueCibernetico;
import com.masuda.importador.service.ProcessadorRegistro;
import com.masuda.importador.validacao.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ImportadorRunner implements ApplicationRunner {

    private final LeitorCsv leitor = new LeitorCsv();
    private final ConversorAtaque conversor = new ConversorAtaque();

    private final Validador<RegistroCsv> validador = new ValidadorComposto<>(List.of(
            new ValidadorDeRede(),
            new ValidadorDeDominio(),
            new ValidadorDeMetricas(),
            new ValidadorDeTextos()));
    ProcessadorRegistro processador = new ProcessadorRegistro(validador, conversor);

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

        AtomicInteger convertidos = new AtomicInteger();
        AtomicInteger rejeitados = new AtomicInteger();
        try {
            leitor.ler(caminho, registro -> {
                try{
                    AtaqueCibernetico ataque = processador.processar(registro);
                    if (convertidos.incrementAndGet() <= 3) {
                        System.out.println(ataque);
                    }
                } catch (ImportacaoException e) {
                    if (rejeitados.incrementAndGet() <= 5) {
                        if (e instanceof RegistroInvalidoException invalido) {
                            System.err.println("Registro " + invalido.getNumeroRegistro() + ":");
                            for (ErroValidacao erro : invalido.getErros()) {
                                System.err.println("  - " + erro.campo() + " = '" + erro.valorRecebido()
                                        + "': " + erro.motivo());
                            }
                        } else {
                            System.err.println("Registro " + registro.getRecordNumber() + ": " + e.getMessage());
                        }
                    }
                }
            });
            long total = leitor.contar(caminho);
            System.out.println("Registros lidos: " + total + " | Convertidos: " + convertidos + " | Rejeitados: " + rejeitados);
        }catch (ArquivoInvalidoException e){
            System.err.println("Arquivo inválido: " + e.getMessage());
        }
        catch (IOException e){
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
        }

    }
}