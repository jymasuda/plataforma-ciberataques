package com.masuda.api.dto;

import com.masuda.api.model.*;

import java.time.LocalDateTime;

public record AtaqueResponse(
        Long id,
        LocalDateTime timestamp,
        String ipOrigem,
        String ipDestino,
        Integer portaOrigem,
        Integer portaDestino,
        Protocolo protocolo,
        Integer tamanhoPacote,
        TipoPacote tipoPacote,
        TipoTrafego tipoTrafego,
        String payload,
        String indicadoresMalware,
        Double pontuacaoAnomalia,
        String alertas,
        TipoAtaque tipoAtaque,
        String assinaturaAtaque,
        AcaoTomada acaoTomada,
        NivelSeveridade nivelSeveridade,
        String informacaoUsuario,
        String informacaoDispositivo,
        String segmentoRede,
        String geolocalizacao,
        String informacaoProxy,
        String logsFirewall,
        String alertasIdsIps,
        String fonteLog

) {
    public static AtaqueResponse de(AtaqueCibernetico a){
        return new AtaqueResponse(a.getId(), a.getTimestamp(),
                a.getIpOrigem().valor(), a.getIpDestino().valor(),
                a.getPortaOrigem().valor(), a.getPortaDestino().valor(),
                a.getProtocolo(), a.getTamanhoPacote(), a.getTipoPacote(),
                a.getTipoTrafego(), a.getPayload(), a.getIndicadoresMalware(),
                a.getPontuacaoAnomalia(), a.getAlertas(), a.getTipoAtaque(),
                a.getAssinaturaAtaque(), a.getAcaoTomada(), a.getNivelSeveridade(),
                a.getInformacaoUsuario(), a.getInformacaoDispositivo(),
                a.getSegmentoRede(), a.getGeolocalizacao(),
                a.getInformacaoProxy(), a.getLogsFirewall(),
                a.getAlertasIdsIps(), a.getFonteLog());

    }
}
