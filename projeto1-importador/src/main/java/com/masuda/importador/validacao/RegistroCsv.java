package com.masuda.importador.validacao;

import org.apache.commons.csv.CSVRecord;

import java.util.Map;

public record RegistroCsv(long numero, Map<String, String> valores) {

    public static RegistroCsv de(CSVRecord registro) {
        return new RegistroCsv(registro.getRecordNumber(), registro.toMap());
    }

    public String valor(String coluna) {
        String v = valores.get(coluna);
        return v == null ? "" : v;
    }
}