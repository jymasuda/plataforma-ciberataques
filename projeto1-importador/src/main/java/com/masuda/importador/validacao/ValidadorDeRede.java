package com.masuda.importador.validacao;

import com.masuda.importador.model.EnderecoIp;
import com.masuda.importador.model.Porta;

import java.util.List;

public class ValidadorDeRede extends ValidadorBase<RegistroCsv> {

    @Override
    protected void validarCampos(RegistroCsv registro, List<ErroValidacao> erros) {
        validarIp(erros, "Source IP Address", registro.valor("Source IP Address"));
        validarIp(erros, "Destination IP Address", registro.valor("Destination IP Address"));

        exigirInteiroEntre(erros, "Source Port", registro.valor("Source Port"), 0, 65535);
        exigirInteiroEntre(erros, "Destination Port", registro.valor("Destination Port"), 0, 65535);
    }

    private void validarIp(List<ErroValidacao> erros, String campo, String valor) {
        if (exigirPreenchido(erros, campo, valor) && !EnderecoIp.eValido(valor)) {
            erro(erros, campo, valor, "IPv4 inválido");
        }
    }

}