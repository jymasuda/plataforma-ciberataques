package com.masuda.importador.model;

public enum TipoTrafego {
    HTTP,
    DNS,
    FTP;

    public static TipoTrafego deCsv(String valor) {
        if (valor != null) {
            try {
                return valueOf(valor.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                // throw abaixo
            }
        }
        throw new IllegalArgumentException("Tipo de Tráfego desconhecido: " + valor);
    }
}
