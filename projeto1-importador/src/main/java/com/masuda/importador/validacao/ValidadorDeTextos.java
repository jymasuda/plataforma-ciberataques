package com.masuda.importador.validacao;

import java.util.List;

public class ValidadorDeTextos extends ValidadorBase<RegistroCsv> {
    @Override
    protected void validarCampos(RegistroCsv registro, List<ErroValidacao> erros) {
        exigirPreenchido(erros, "Payload Data", registro.valor("Payload Data"));
        exigirPreenchido(erros, "Attack Signature", registro.valor("Attack Signature"));
        exigirPreenchido(erros, "User Information", registro.valor("User Information"));
        exigirPreenchido(erros, "Device Information", registro.valor("Device Information"));
        exigirPreenchido(erros, "Network Segment", registro.valor("Network Segment"));
        exigirPreenchido(erros, "Geo-location Data", registro.valor("Geo-location Data"));
        exigirPreenchido(erros, "Log Source", registro.valor("Log Source"));
    }
}
