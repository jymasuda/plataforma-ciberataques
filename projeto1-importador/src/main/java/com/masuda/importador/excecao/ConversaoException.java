package com.masuda.importador.excecao;


public class ConversaoException extends ImportacaoException {
    private final String coluna;
    private final String valor;
    private final String motivo;

    public ConversaoException(String coluna, String valor, String motivo, Throwable causa) {
        super("Coluna '" + coluna + "', valor '" + valor + "': " + motivo, causa);
        this.coluna = coluna;
        this.valor = valor;
        this.motivo = motivo;
    }

    public String getColuna() {
        return coluna;
    }

    public String getValor() {
        return valor;
    }

    public String getMotivo() {
        return motivo;
    }
}
