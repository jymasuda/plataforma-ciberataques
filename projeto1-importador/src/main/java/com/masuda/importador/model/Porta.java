package com.masuda.importador.model;

public record Porta(int valor) {
    public static final int MIN = 0;
    public static final int MAX = 65535;

    public Porta {
        if (!eValida(valor)) {
            throw new IllegalArgumentException(
                    "O valor da porta deve estar entre " + MIN + " e " + MAX + ", recebido: " + valor);
        }
    }

    public static boolean eValida(int valor) {
        return valor >= MIN && valor <= MAX;
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}
