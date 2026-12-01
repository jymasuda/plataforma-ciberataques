package com.masuda.importador.validacao;

import com.masuda.importador.CsvDeTeste;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ValidadorCompostoTest {

    private final ValidadorComposto<RegistroCsv> validador = new ValidadorComposto<>(List.of(
            new ValidadorDeRede(),
            new ValidadorDeDominio(),
            new ValidadorDeMetricas(),
            new ValidadorDeTextos()));

    @Test
    void validar_VariosCamposRuins_AcumulaTodosOsErros() throws IOException {
        var valores = CsvDeTeste.valores();
        valores.put("Source IP Address", "999.1.1.1");   // ValidadorDeRede
        valores.put("Source Port", "70000");              // ValidadorDeRede
        valores.put("Severity Level", "Extreme");         // ValidadorDeDominio
        valores.put("Anomaly Scores", "150");             // ValidadorDeMetricas
        valores.put("Payload Data", "");                  // ValidadorDeTextos
        var bruto = RegistroCsv.de(CsvDeTeste.registro(CsvDeTeste.linha(valores)));

        List<ErroValidacao> erros = validador.validar(bruto);

        assertThat(erros).hasSize(5);
        assertThat(erros).extracting(ErroValidacao::campo)
                .containsExactlyInAnyOrder(
                        "Source IP Address",
                        "Source Port",
                        "Severity Level",
                        "Anomaly Scores",
                        "Payload Data");
    }

    @Test
    void validar_RegistroValido_NaoRetornaErros() throws IOException {
        var bruto = RegistroCsv.de(CsvDeTeste.registro(CsvDeTeste.linhaValida("abc")));

        assertThat(validador.validar(bruto)).isEmpty();
    }
}