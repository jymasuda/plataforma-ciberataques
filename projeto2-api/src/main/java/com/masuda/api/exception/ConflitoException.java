package com.masuda.api.exception;


public class ConflitoException extends ExcecaoI18n {
    public ConflitoException(String chave, Object... args) {
        super(chave, args);
    }
}