package com.masuda.importador.service;

import com.masuda.importador.csv.ConversorAtaque;
import com.masuda.importador.excecao.ConversaoException;
import com.masuda.importador.excecao.RegistroInvalidoException;
import com.masuda.importador.model.AtaqueCibernetico;
import com.masuda.importador.validacao.ErroValidacao;
import com.masuda.importador.validacao.RegistroCsv;
import com.masuda.importador.validacao.Validador;
import org.apache.commons.csv.CSVRecord;

import java.util.List;

public class ProcessadorRegistro {

    private final Validador<RegistroCsv> validador;
    private final ConversorAtaque conversor;

    public ProcessadorRegistro(Validador<RegistroCsv> validador, ConversorAtaque conversor) {
        this.validador = validador;
        this.conversor = conversor;
    }

    public AtaqueCibernetico processar(CSVRecord registro) {
        if (!registro.isConsistent()) {
            throw new ConversaoException("(linha inteira)", null,
                    "número de colunas diferente do cabeçalho", null);
        }

        RegistroCsv bruto = RegistroCsv.de(registro);
        List<ErroValidacao> erros = validador.validar(bruto);

        if (!erros.isEmpty()) {
            throw new RegistroInvalidoException(bruto.numero(), erros);
        }
        return conversor.converter(registro);
    }
}