package com.masuda.importador.validacao;

import java.util.List;

public interface Validador<T> {
    List<ErroValidacao> validar(T objeto);
}
