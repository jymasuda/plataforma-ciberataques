package com.masuda.importador.service;

import com.masuda.importador.CsvDeTeste;
import com.masuda.importador.csv.ConversorAtaque;
import com.masuda.importador.excecao.ConversaoException;
import com.masuda.importador.excecao.RegistroInvalidoException;
import com.masuda.importador.model.AtaqueCibernetico;
import com.masuda.importador.model.TipoAtaque;
import com.masuda.importador.validacao.ValidadorComposto;
import com.masuda.importador.validacao.ValidadorDeDominio;
import com.masuda.importador.validacao.ValidadorDeMetricas;
import com.masuda.importador.validacao.ValidadorDeRede;
import com.masuda.importador.validacao.ValidadorDeTextos;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProcessadorRegistroTest {

    private final ProcessadorRegistro processador = new ProcessadorRegistro(
            new ValidadorComposto<>(List.of(
                    new ValidadorDeRede(),
                    new ValidadorDeDominio(),
                    new ValidadorDeMetricas(),
                    new ValidadorDeTextos())),
            new ConversorAtaque());

    @Test
    void processar_RegistroValido_DevolveAtaque() throws IOException {
        var registro = CsvDeTeste.registro(CsvDeTeste.linhaValida("abc"));

        AtaqueCibernetico ataque = processador.processar(registro);

        assertThat(ataque.getTipoAtaque()).isEqualTo(TipoAtaque.MALWARE);
        assertThat(ataque.getHashRegistro()).hasSize(64);
    }

    @Test
    void processar_RegistroInvalido_LancaRegistroInvalidoException() throws IOException {
        var valores = CsvDeTeste.valores();
        valores.put("Source Port", "70000");
        valores.put("Source IP Address", "999.1.1.1");
        var registro = CsvDeTeste.registro(CsvDeTeste.linha(valores));

        assertThatThrownBy(() -> processador.processar(registro))
                .isInstanceOf(RegistroInvalidoException.class)
                .satisfies(e -> {
                    var erros = ((RegistroInvalidoException) e).getErros();
                    assertThat(erros).hasSize(2);
                    assertThat(erros).extracting("campo")
                            .containsExactlyInAnyOrder("Source Port", "Source IP Address");
                });
    }

    @Test
    void processar_PortaNaoNumerica_RejeitaNaValidacaoAntesDaConversao() throws IOException {
        var valores = CsvDeTeste.valores();
        valores.put("Source Port", "abc");
        var registro = CsvDeTeste.registro(CsvDeTeste.linha(valores));

        // "abc" seria um erro de conversão, mas a validação vem primeiro
        assertThatThrownBy(() -> processador.processar(registro))
                .isInstanceOf(RegistroInvalidoException.class);
    }

    @Test
    void processar_LinhaComColunasFaltando_LancaConversaoException() throws IOException {
        var registro = CsvDeTeste.registro("a,b,c");

        assertThatThrownBy(() -> processador.processar(registro))
                .isInstanceOf(ConversaoException.class);
    }
}