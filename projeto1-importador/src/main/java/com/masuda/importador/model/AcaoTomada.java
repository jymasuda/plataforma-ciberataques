package com.masuda.importador.model;

public enum AcaoTomada {
    LOGGED("Logged"),
    BLOCKED("Blocked"),
    IGNORED("Ignored");

    private final String descricaoCsv;

    AcaoTomada(String descricaoCsv) {
        this.descricaoCsv = descricaoCsv;
    }

    public String getDescricaoCsv() {
        return descricaoCsv;
    }

    public static AcaoTomada deCsv(String valor) {
        if (valor != null) {
            for (AcaoTomada acao : values()) {
                if (acao.descricaoCsv.equalsIgnoreCase(valor.trim())) {
                    return acao;
                }
            }
        }
        throw new IllegalArgumentException("Ação tomada desconhecida: " + valor);
    }
}
