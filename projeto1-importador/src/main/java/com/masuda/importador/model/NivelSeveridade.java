package com.masuda.importador.model;

public enum NivelSeveridade {
    LOW("Low"), MEDIUM("Medium"), HIGH("High");

    private final String descricaoCsv;

    NivelSeveridade(String descricaoCsv) {
        this.descricaoCsv = descricaoCsv;
    }

    public String getDescricaoCsv() {
        return descricaoCsv;
    }

    public static NivelSeveridade deCsv(String valor) {
        if (valor != null) {
            for (NivelSeveridade nivel : values()) {
                if (nivel.descricaoCsv.equalsIgnoreCase(valor.trim())) {
                    return nivel;
                }
            }
        }
        throw new IllegalArgumentException("Nível de severidade desconhecido: " + valor);
    }
}
