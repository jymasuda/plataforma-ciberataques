package com.masuda.importador.csv;

import com.masuda.importador.CsvDeTeste;
import com.masuda.importador.excecao.ArquivoInvalidoException;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LeitorCsvTest {

    private final LeitorCsv leitor = new LeitorCsv();

    @Test
    void contar_ArquivoCom10Linhas_Retorna10(@TempDir Path tmp) throws IOException {
        String[] linhas = IntStream.range(0, 10)
                .mapToObj(i -> CsvDeTeste.linhaValida("payload" + i))
                .toArray(String[]::new);
        Path csv = CsvDeTeste.escrever(tmp, linhas);

        assertThat(leitor.contar(csv)).isEqualTo(10);
    }

    @Test
    void ler_Registros_EntregaCadaUmAoConsumidor(@TempDir Path tmp) throws IOException {
        Path csv = CsvDeTeste.escrever(tmp,
                CsvDeTeste.linhaValida("a"), CsvDeTeste.linhaValida("b"));
        List<CSVRecord> recebidos = new ArrayList<>();

        leitor.ler(csv, recebidos::add);

        assertThat(recebidos).hasSize(2);
        assertThat(recebidos.get(0).get("Payload Data")).isEqualTo("a");
        assertThat(recebidos.get(1).get("Payload Data")).isEqualTo("b");
        assertThat(recebidos.get(0).getRecordNumber()).isEqualTo(1);
    }

    @Test
    void contar_CampoComVirgula_ContaUmRegistroSo(@TempDir Path tmp) throws IOException {
        Path csv = CsvDeTeste.escrever(tmp, CsvDeTeste.linhaValida("um, dois, tres"));

        assertThat(leitor.contar(csv)).isEqualTo(1);
    }

    @Test
    void ler_CabecalhoCom24Colunas_LancaArquivoInvalidoException(@TempDir Path tmp) throws IOException {
        String cabecalho = String.join(",",
                IntStream.range(0, 24).mapToObj(i -> "c" + i).toList());
        Path csv = Files.writeString(tmp.resolve("curto.csv"), cabecalho + "\n");

        assertThatThrownBy(() -> leitor.contar(csv))
                .isInstanceOf(ArquivoInvalidoException.class)
                .hasMessageContaining("25");
    }
}