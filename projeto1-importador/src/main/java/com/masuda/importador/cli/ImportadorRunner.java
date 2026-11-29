package com.masuda.importador.cli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ImportadorRunner implements CommandLineRunner {
    @Override
    public void run(String... args) {
        System.out.println("Importador iniciado. Argumentos: " + String.join(" ", args));
    }
}
