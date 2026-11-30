package com.masuda.importador.validacao;

import java.util.ArrayList;
import java.util.List;

public class ValidadorComposto<T> implements Validador<T> {
    private final List<Validador<T>> validadores;

    public ValidadorComposto(List<Validador<T>> validadores) {
        this.validadores = List.copyOf(validadores);
    }

    @Override
    public List<ErroValidacao> validar(T objeto) {
        List<ErroValidacao> todos = new ArrayList<>();
        for (Validador<T> validador : validadores) {
            todos.addAll(validador.validar(objeto));
        }
        return todos;
    }
}
