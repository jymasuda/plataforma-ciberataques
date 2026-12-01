package com.masuda.importador.validacao;

import com.masuda.importador.CsvDeTeste;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ValidadorDeRedeTest {

    private final ValidadorDeRede validador = new ValidadorDeRede();

    @Test
    void validar_PortaAcimaDe65535_RetornaErro() throws IOException {
        var valores = CsvDeTeste.valores();
        valores.put("Source Port", "70000");
        var bruto = RegistroCsv.de(CsvDeTeste.registro(CsvDeTeste.linha(valores)));

        List<ErroValidacao> erros = validador.validar(bruto);

        assertThat(erros).hasSize(1);
        assertThat(erros.get(0).campo()).isEqualTo("Source Port");
    }

    @Test
    void validar_IpInvalido_RetornaErro() throws IOException {
        var valores = CsvDeTeste.valores();
        valores.put("Source IP Address", "139.165.16");
        var bruto = RegistroCsv.de(CsvDeTeste.registro(CsvDeTeste.linha(valores)));

        List<ErroValidacao> erros = validador.validar(bruto);

        assertThat(erros).hasSize(1);
        assertThat(erros.get(0).campo()).isEqualTo("Source IP Address");
    }
}