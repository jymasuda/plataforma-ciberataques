package com.masuda.importador.validacao;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public abstract class ValidadorBase<T> implements Validador<T> {

    @Override
    public final List<ErroValidacao> validar(T objeto) {
        List<ErroValidacao> erros = new ArrayList<>();
        validarCampos(objeto, erros);
        return erros;
    }

    protected abstract void validarCampos(T objeto, List<ErroValidacao> erros);


    protected void erro(List<ErroValidacao> erros, String campo, String valor, String motivo) {
        erros.add(new ErroValidacao(campo, valor, motivo));
    }

    protected boolean exigirPreenchido(List<ErroValidacao> erros, String campo, String valor) {
        if (valor == null || valor.isBlank()) {
            erro(erros, campo, valor, "campo obrigatório vazio");
            return false;
        }
        return true;
    }

    protected void exigirInteiroEntre(List<ErroValidacao> erros, String campo, String valor, long minimo, long maximo) {
        if (!exigirPreenchido(erros, campo, valor)) return;
        try {
            long numero = Long.parseLong(valor);
            if (numero < minimo || numero > maximo) {
                erro(erros, campo, valor, "deve estar entre " + minimo + " e " + maximo);
            }
        } catch (NumberFormatException e) {
            erro(erros, campo, valor, "não é um número inteiro");
        }
    }

    protected void exigirDecimalEntre(List<ErroValidacao> erros, String campo, String valor, double minimo, double maximo) {
        if (!exigirPreenchido(erros, campo, valor)) return;
        try {
            double numero = Double.parseDouble(valor);
            if (Double.isNaN(numero) || numero < minimo || numero > maximo) {
                erro(erros, campo, valor, "deve estar entre " + minimo + " e " + maximo);
            }
        } catch (NumberFormatException e) {
            erro(erros, campo, valor, "não é um número decimal");
        }
    }

    protected void exigirConversao(List<ErroValidacao> erros, String campo, String valor, Function<String, ?> conversor, String motivo) {
        try {
            conversor.apply(valor);
        } catch (RuntimeException e) {
            erro(erros, campo, valor, motivo);
        }
    }
}