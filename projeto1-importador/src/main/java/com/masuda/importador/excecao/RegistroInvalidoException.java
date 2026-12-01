package com.masuda.importador.excecao;

import com.masuda.importador.validacao.ErroValidacao;

import java.util.List;

public class RegistroInvalidoException extends ImportacaoException {

    private final long numeroRegistro;
    private final List<ErroValidacao> erros;

    public RegistroInvalidoException(long numeroRegistro, List<ErroValidacao> erros) {
        super("Registro " + numeroRegistro + " inválido: " + erros.size() + " erro(s)");
        this.numeroRegistro = numeroRegistro;
        this.erros = List.copyOf(erros);
    }

    public long getNumeroRegistro() {
        return numeroRegistro;
    }

    public List<ErroValidacao> getErros() {
        return erros;
    }
}
