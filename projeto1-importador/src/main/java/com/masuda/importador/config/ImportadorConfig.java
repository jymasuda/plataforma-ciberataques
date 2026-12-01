package com.masuda.importador.config;

import com.masuda.importador.csv.ConversorAtaque;
import com.masuda.importador.csv.LeitorCsv;
import com.masuda.importador.service.ProcessadorRegistro;
import com.masuda.importador.validacao.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ImportadorConfig {

    @Bean
    LeitorCsv leitorCsv() {
        return new LeitorCsv();
    }

    @Bean
    ConversorAtaque conversorAtaque() {
        return new ConversorAtaque();
    }

    @Bean
    Validador<RegistroCsv> validadorDeRegistro() {
        return new ValidadorComposto<>(List.of(
                new ValidadorDeRede(),
                new ValidadorDeDominio(),
                new ValidadorDeMetricas(),
                new ValidadorDeTextos()));
    }

    @Bean
    ProcessadorRegistro processadorRegistro(Validador<RegistroCsv> validador,
                                            ConversorAtaque conversor) {
        return new ProcessadorRegistro(validador, conversor);
    }
}