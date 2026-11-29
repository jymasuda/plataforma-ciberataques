package com.masuda.importador.model;

public record EnderecoIp(String valor) {
    public EnderecoIp {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Endereço IP não pode ser vazio");
        }
        valor = valor.trim();
        if (!eValido(valor)) {
            throw new IllegalArgumentException("IPv4 inválido: " + valor);
        }
    }

    public static boolean eValido(String valor) {
        if (valor == null) return false;
        String[] blocos = valor.trim().split("\\.", -1);
        if (blocos.length != 4) return false;

        for (String bloco : blocos) {
            if (bloco.isEmpty() || bloco.length() > 3) return false;
            for (char c : bloco.toCharArray()) {
                if (c < '0' || c > '9') return false;
            }
            if (Integer.parseInt(bloco) > 255) return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return valor;
    }
}
