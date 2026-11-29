package com.masuda.importador.model;

public enum TipoPacote {
    DATA("Data"),
    CONTROL("Control");

    private final String descricaoCsv;

    TipoPacote(String descricaoCsv) {
        this.descricaoCsv = descricaoCsv;
    }

    public String getDescricaoCsv() {
        return descricaoCsv;
    }

    public static TipoPacote deCsv(String valor) {
        if (valor != null) {
            for (TipoPacote tipo : values()) {
                if (tipo.descricaoCsv.equalsIgnoreCase(valor.trim())) {
                    return tipo;
                }
            }
        }
        throw new IllegalArgumentException("Tipo de pacote desconhecido: " + valor);
    }
}
