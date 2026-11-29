package com.masuda.importador.model;

public enum TipoAtaque {
    MALWARE("Malware"),
    DDOS("DDoS"),
    INTRUSION("Intrusion");

    private final String descricaoCsv;

    TipoAtaque(String descricaoCsv) {
        this.descricaoCsv = descricaoCsv;
    }

    public String getDescricaoCsv() {
        return descricaoCsv;
    }

    public static TipoAtaque deCsv(String valor) {
        if (valor != null) {
            for (TipoAtaque tipo : values()) {
                if (tipo.descricaoCsv.equalsIgnoreCase(valor.trim())) {
                    return tipo;
                }
            }
        }
        throw new IllegalArgumentException("Tipo de ataque desconhecido: " + valor);
    }
}
