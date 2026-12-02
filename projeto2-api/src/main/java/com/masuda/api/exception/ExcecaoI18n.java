package com.masuda.api.exception;

public abstract class ExcecaoI18n extends RuntimeException {

    private final String chave;
    private final Object[] args;

    protected ExcecaoI18n(String chave, Object... args) {
        super(chave);                    // o texto real vem do MessageSource
        this.chave = chave;
        this.args = args;
    }

    public String getChave() { return chave; }
    public Object[] getArgs() { return args; }
}