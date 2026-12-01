package com.masuda.importador.excecao;

public abstract class ImportacaoException extends RuntimeException {
    protected ImportacaoException(String mensagem) {
        super(mensagem);
    }

    protected ImportacaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}