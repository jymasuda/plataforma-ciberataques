package com.masuda.importador.cli;

import com.masuda.importador.service.ImportacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;

class ImportadorRunnerTest {

    @Test
    void run_SemArgumentoArquivo_CodigoSaida1() {
        var runner = new ImportadorRunner(mock(ImportacaoService.class));

        runner.run(new DefaultApplicationArguments());

        assertThat(runner.getExitCode()).isEqualTo(1);
    }

    @Test
    void run_ArquivoInexistente_CodigoSaida1() {
        var runner = new ImportadorRunner(mock(ImportacaoService.class));

        runner.run(new DefaultApplicationArguments("--arquivo=nao/existe.csv"));

        assertThat(runner.getExitCode()).isEqualTo(1);
    }
}
