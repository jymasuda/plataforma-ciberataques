package com.masuda.importador.relatorio;

import com.masuda.importador.excecao.ConversaoException;
import com.masuda.importador.excecao.ImportacaoException;
import com.masuda.importador.excecao.RegistroInvalidoException;
import com.masuda.importador.validacao.ErroValidacao;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RelatorioErros implements AutoCloseable {

    private static final DateTimeFormatter FORMATO_NOME =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private static final CSVFormat FORMATO = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader("registro", "etapa", "coluna", "valor_recebido", "motivo")
            .get();

    private final Path diretorio;
    private CSVPrinter impressora;
    private Path caminho;
    private long totalLinhas;

    public RelatorioErros(Path diretorio) {
        this.diretorio = diretorio;
    }

    public void registrar(long numeroRegistro, ImportacaoException erro) {
        if (erro instanceof RegistroInvalidoException invalido) {
            for (ErroValidacao err : invalido.getErros()) {
                escrever(numeroRegistro, "VALIDACAO", err.campo(), err.valorRecebido(), err.motivo());
            }
        } else if (erro instanceof ConversaoException conversao) {
            escrever(numeroRegistro, "CONVERSAO", conversao.getColuna(), conversao.getValor(), conversao.getMotivo());
        } else {
            escrever(numeroRegistro, "OUTRO", null, null, erro.getMessage());
        }

    }

    public void registrarFalhaDeGravacao(long numeroRegistro, String motivo) {
        escrever(numeroRegistro, "GRAVACAO", "(banco de dados)", null, motivo);
    }


    private void escrever(long numero, String etapa, String coluna, String valor, String motivo) {
        try {
            abrirSeNecessario().printRecord(numero, etapa, coluna, valor, motivo);
            totalLinhas++;
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao escrever o relatório de erros", e);
        }
    }

    private CSVPrinter abrirSeNecessario() throws IOException {
        if (impressora == null) {
            Files.createDirectories(diretorio);
            caminho = diretorio.resolve("erros-" + LocalDateTime.now().format(FORMATO_NOME) + ".csv");
            impressora = new CSVPrinter(
                    Files.newBufferedWriter(caminho, StandardCharsets.UTF_8), FORMATO);
        }
        return impressora;
    }

    public Path getCaminho() {
        return caminho;
    }

    public long getTotalLinhas() {
        return totalLinhas;
    }

    @Override
    public void close() throws IOException {
        if (impressora != null) impressora.close();
    }
}