package com.masuda.importador.csv;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class LeitorCsv {
    public long contar(Path arquivo) throws IOException {
        var formato = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .get();

        try (Reader reader = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8);
             CSVParser parser = formato.parse(reader)) {

            if (parser.getHeaderNames().size() != 25) {
                throw new IllegalStateException("Esperadas 25 colunas, encontradas "
                        + parser.getHeaderNames().size());
            }
            long total = 0;
            for (CSVRecord registro : parser) {
                total++;
            }
            return total;
        }
    }
}
