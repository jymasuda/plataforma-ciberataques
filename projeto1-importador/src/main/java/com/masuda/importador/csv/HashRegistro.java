package com.masuda.importador.csv;

import org.apache.commons.csv.CSVRecord;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class HashRegistro {
    private static final String SEPARADOR = "\u001F";

    private HashRegistro() {
    }

    public static String calcular(CSVRecord registro) {
        String texto = String.join(SEPARADOR, registro.toList());
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }
}
