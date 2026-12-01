package com.masuda.importador.csv;

import com.masuda.importador.CsvDeTeste;
import com.masuda.importador.excecao.ConversaoException;
import com.masuda.importador.model.AtaqueCibernetico;
import com.masuda.importador.model.TipoAtaque;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversorAtaqueTest {

    private final ConversorAtaque conversor = new ConversorAtaque();

    @Test
    void converter_LinhaValida_PreencheOsCampos() throws IOException {
        var registro = CsvDeTeste.registro(CsvDeTeste.linhaValida("abc"));

        AtaqueCibernetico ataque = conversor.converter(registro);

        assertThat(ataque.getPortaOrigem().valor()).isEqualTo(31225);
        assertThat(ataque.getTipoAtaque()).isEqualTo(TipoAtaque.MALWARE);
        assertThat(ataque.getTimestamp()).isEqualTo(LocalDateTime.of(2023, 5, 30, 6, 33, 58));
        assertThat(ataque.getHashRegistro()).hasSize(64);
    }

    @Test
    void converter_CampoOpcionalVazio_ViraNulo() throws IOException {
        var valores = CsvDeTeste.valores();
        valores.put("Malware Indicators", "");
        var registro = CsvDeTeste.registro(CsvDeTeste.linha(valores));

        assertThat(conversor.converter(registro).getIndicadoresMalware()).isNull();
    }

    @Test
    void converter_PortaNaoNumerica_LancaConversaoException() throws IOException {
        var valores = CsvDeTeste.valores();
        valores.put("Source Port", "abc");
        var registro = CsvDeTeste.registro(CsvDeTeste.linha(valores));

        assertThatThrownBy(() -> conversor.converter(registro))
                .isInstanceOf(ConversaoException.class)
                .extracting("coluna").isEqualTo("Source Port");
    }

    @Test
    void converter_LinhaComColunasFaltando_LancaConversaoException() throws IOException {
        var registro = CsvDeTeste.registro("a,b,c");

        assertThatThrownBy(() -> conversor.converter(registro))
                .isInstanceOf(ConversaoException.class);
    }
}