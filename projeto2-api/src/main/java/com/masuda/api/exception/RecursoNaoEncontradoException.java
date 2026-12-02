package com.masuda.api.exception;

public class RecursoNaoEncontradoException extends ExcecaoI18n {
    public RecursoNaoEncontradoException(String chave, Object... args) {
        super(chave, args);
    }
}