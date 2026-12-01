package com.masuda.importador.csv;

import com.masuda.importador.CsvDeTeste;
import com.masuda.importador.model.AtaqueCibernetico;
import com.masuda.importador.validacao.RegistroCsv;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class HashRegistroTest {

    private final ConversorAtaque conversor = new ConversorAtaque();

    @Test
    void calcular_MesmoDados_GeraMesmoHash() throws IOException{
        var registro = CsvDeTeste.registro(CsvDeTeste.linhaValida("abc"));
        var registro2 = CsvDeTeste.registro(CsvDeTeste.linhaValida("abc"));

        assertThat(HashRegistro.calcular(registro)).isEqualTo(HashRegistro.calcular(registro2));
    }

    @Test
    void calcular_DadosDiferentes_GeraHashDiferente() throws IOException{
        var registro = CsvDeTeste.registro(CsvDeTeste.linhaValida("abc"));
        var registro2 = CsvDeTeste.registro(CsvDeTeste.linhaValida("def"));

        assertThat(HashRegistro.calcular(registro)).isNotEqualTo(HashRegistro.calcular(registro2));
    }
}
