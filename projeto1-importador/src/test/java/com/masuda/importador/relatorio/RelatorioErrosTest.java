package com.masuda.importador.relatorio;

import com.masuda.importador.excecao.RegistroInvalidoException;
import com.masuda.importador.validacao.ErroValidacao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class RelatorioErrosTest {

    @Test
    void semErros_NaoCriaArquivo(@TempDir Path dir) throws IOException {
        RelatorioErros relatorio = new RelatorioErros(dir);
        relatorio.close();

        assertThat(relatorio.getCaminho()).isNull();
        assertThat(dir).isEmptyDirectory();
    }

    @Test
    void registrar_RegistroComDoisErros_EscreveDuasLinhas(@TempDir Path dir) throws IOException {
        RelatorioErros relatorio = new RelatorioErros(dir);
        relatorio.registrar(2, new RegistroInvalidoException(2, List.of(
                new ErroValidacao("Source Port", "70000", "fora do intervalo"),
                new ErroValidacao("Source IP Address", "999.1.1.1", "IPv4 inválido"))));
        relatorio.close();                       // fecha ANTES de ler o arquivo

        List<String> linhas = Files.readAllLines(relatorio.getCaminho());
        assertThat(linhas).hasSize(3);           // cabeçalho + 2 erros
        assertThat(linhas.get(0)).isEqualTo("registro;etapa;coluna;valor_recebido;motivo");
    }
}