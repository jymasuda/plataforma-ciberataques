package com.masuda.importador;


import com.masuda.importador.excecao.ArquivoInvalidoException;
import com.masuda.importador.repository.AtaqueRepository;
import com.masuda.importador.service.ImportacaoService;
import com.masuda.importador.service.ResumoImportacao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@SpringBootTest(properties = "importador.relatorio.diretorio=target/relatorios-teste")
@ActiveProfiles("test")
class ImportacaoIntegracaoTest {

    @Autowired
    ImportacaoService servico;
    @Autowired
    AtaqueRepository repository;
    @Autowired
    Environment ambiente;
    @TempDir
    Path tmp;

    @BeforeEach
    void limparTabela() {
        // trava de segurança: nunca limpar o banco real
        assertThat(ambiente.getProperty("spring.datasource.url")).endsWith("_test");
        repository.deleteAllInBatch();
    }

    @Test
    void importar_ArquivoValido_InsereTodos() throws IOException {
        Path csv = CsvDeTeste.escrever(tmp,
                CsvDeTeste.linhaValida("a"), CsvDeTeste.linhaValida("b"), CsvDeTeste.linhaValida("c"));

        ResumoImportacao r = servico.importar(csv);

        assertThat(r.inseridos()).isEqualTo(3);
        assertThat(r.rejeitados()).isZero();
        assertThat(r.relatorioErros()).isNull();
        assertThat(repository.count()).isEqualTo(3);
        conferirIgualdade(r);
    }

    @Test
    void importar_DuasVezes_NaoDuplicaRegistros() throws IOException {
        Path csv = CsvDeTeste.escrever(tmp,
                CsvDeTeste.linhaValida("a"), CsvDeTeste.linhaValida("b"), CsvDeTeste.linhaValida("c"));

        servico.importar(csv);
        ResumoImportacao segunda = servico.importar(csv);

        assertThat(segunda.inseridos()).isZero();
        assertThat(segunda.duplicados()).isEqualTo(3);
        assertThat(segunda.falhasDeGravacao()).isZero();
        assertThat(repository.count()).isEqualTo(3);
        conferirIgualdade(segunda);
    }

    @Test
    void importar_ArquivoComErros_GeraRelatorio() throws IOException {
        var ruim = CsvDeTeste.valores();
        ruim.put("Source Port", "70000");
        ruim.put("Source IP Address", "999.1.1.1");

        Path csv = CsvDeTeste.escrever(tmp,
                CsvDeTeste.linhaValida("a"),
                CsvDeTeste.linhaValida("b"),
                CsvDeTeste.linha(ruim),          // 2 erros de validação
                "a,b,c");                        // colunas faltando

        ResumoImportacao r = servico.importar(csv);

        assertThat(r.lidos()).isEqualTo(4);
        assertThat(r.rejeitados()).isEqualTo(2);
        assertThat(r.inseridos()).isEqualTo(2);
        List<String> linhas = Files.readAllLines(r.relatorioErros());
        assertThat(linhas).hasSize(4);           // cabeçalho + 2 + 1
        assertThat(linhas).anyMatch(l -> l.contains("999.1.1.1"));
        conferirIgualdade(r);
    }

    @Test
    void importar_LinhaRepetidaNoArquivo_ContaDuplicado() throws IOException {
        String linha = CsvDeTeste.linhaValida("a");
        Path csv = CsvDeTeste.escrever(tmp, linha, linha);

        ResumoImportacao r = servico.importar(csv);

        assertThat(r.inseridos()).isEqualTo(1);
        assertThat(r.duplicados()).isEqualTo(1);
        conferirIgualdade(r);
    }

    @Test
    void importar_ImportacaoParcial_InsereSoOQueFalta() throws IOException {
        Path csv = CsvDeTeste.escrever(tmp, CsvDeTeste.linhaValida("a"), CsvDeTeste.linhaValida("b"),
                CsvDeTeste.linhaValida("c"), CsvDeTeste.linhaValida("d"), CsvDeTeste.linhaValida("e"));
        servico.importar(csv);
        repository.delete(repository.findAll().getFirst());

        ResumoImportacao r = servico.importar(csv);

        assertThat(r.inseridos()).isEqualTo(1);
        assertThat(r.duplicados()).isEqualTo(4);
        assertThat(repository.count()).isEqualTo(5);
    }

    @Test
    void importar_CabecalhoErrado_LancaArquivoInvalido() throws IOException {
        Path csv = Files.writeString(tmp.resolve("x.csv"), "a,b,c\n1,2,3\n");

        assertThatThrownBy(() -> servico.importar(csv))
                .isInstanceOf(ArquivoInvalidoException.class);
    }

    private static void conferirIgualdade(ResumoImportacao r) {
        assertThat(r.lidos()).isEqualTo(
                r.rejeitados() + r.duplicados() + r.falhasDeGravacao() + r.inseridos());
    }
}