package com.masuda.importador.validacao;

import com.masuda.importador.model.*;

import java.util.List;

public class ValidadorDeDominio extends ValidadorBase<RegistroCsv> {

    @Override
    protected void validarCampos(RegistroCsv registro, List<ErroValidacao> erros) {
        exigirConversao(erros, "Protocol", registro.valor("Protocol"), Protocolo::deCsv, "protocolo não reconhecido");
        exigirConversao(erros, "Packet Type", registro.valor("Packet Type"), TipoPacote::deCsv, "tipo de pacote não reconhecido");
        exigirConversao(erros, "Traffic Type", registro.valor("Traffic Type"), TipoTrafego::deCsv, "tipo de tráfego não reconhecido");
        exigirConversao(erros, "Attack Type", registro.valor("Attack Type"), TipoAtaque::deCsv, "tipo de ataque não reconhecido");
        exigirConversao(erros, "Action Taken", registro.valor("Action Taken"), AcaoTomada::deCsv, "ação tomada não reocnhecida");
        exigirConversao(erros, "Severity Level", registro.valor("Severity Level"), NivelSeveridade::deCsv, "nivel de severidade não reconhecido");
    }
}
