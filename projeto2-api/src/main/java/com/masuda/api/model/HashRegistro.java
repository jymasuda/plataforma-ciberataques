package com.masuda.api.model;


import com.masuda.api.dto.AtaqueRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;

public final class HashRegistro {
    private static final String SEPARADOR = "\u001F";
    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private HashRegistro() { }

    public static String calcular(AtaqueRequest r) {
        List<String> valores = List.of(
                texto(r.timestamp() == null ? null : r.timestamp().format(DATA)),
                texto(r.ipOrigem()), texto(r.ipDestino()),
                texto(r.portaOrigem()), texto(r.portaDestino()),
                texto(r.protocolo()), texto(r.tamanhoPacote()),
                texto(r.tipoPacote()), texto(r.tipoTrafego()),
                texto(r.payload()), texto(r.indicadoresMalware()),
                texto(r.pontuacaoAnomalia()), texto(r.alertas()),
                texto(r.tipoAtaque()), texto(r.assinaturaAtaque()),
                texto(r.acaoTomada()), texto(r.nivelSeveridade()),
                texto(r.informacaoUsuario()), texto(r.informacaoDispositivo()),
                texto(r.segmentoRede()), texto(r.geolocalizacao()),
                texto(r.informacaoProxy()), texto(r.logsFirewall()),
                texto(r.alertasIdsIps()), texto(r.fonteLog()));
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(String.join(SEPARADOR, valores).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }

    private static String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }
}