package com.masuda.importador.model;

public enum Protocolo {
    ICMP,
    UDP,
    TCP;

    public static Protocolo deCsv(String valor) {
        if (valor != null) {
            try {
                return valueOf(valor.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                // throw abaixo
            }
        }
        throw new IllegalArgumentException("Protocolo desconhecido: " + valor);
    }
}
