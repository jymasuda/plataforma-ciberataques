package com.masuda.importador.csv;

import com.masuda.importador.excecao.ArquivoInvalidoException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public class LeitorCsv {

    private final CSVFormat formato = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setTrim(true)
            .get();

    public void ler(Path arquivo, Consumer<CSVRecord> acao) throws IOException {

        try (Reader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8);
             CSVParser parser = formato.parse(reader)) {

            if (parser.getHeaderNames().size() != 25) {
                throw new ArquivoInvalidoException("Esperadas 25 colunas, encontradas "
                        + parser.getHeaderNames().size());
            }

            for (CSVRecord registro : parser) {
                acao.accept(registro);
            }
        }
    }

    public long contar(Path arquivo) throws IOException {
        AtomicLong total = new AtomicLong();
        ler(arquivo, registro -> total.incrementAndGet());
        return total.get();
    }
}
