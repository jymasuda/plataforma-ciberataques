package com.masuda.api.dto;

import com.masuda.api.model.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record AtaqueRequest(
        @NotNull @PastOrPresent
        LocalDateTime timestamp,

        @NotBlank @Pattern(regexp = IPV4, message = "{ataque.ip.invalido}")
        String ipOrigem,

        @NotBlank @Pattern(regexp = IPV4, message = "{ataque.ip.invalido}")
        String ipDestino,

        @NotNull @Min(0) @Max(65535)
        Integer portaOrigem,

        @NotNull @Min(0) @Max(65535)
        Integer portaDestino,

        @NotNull
        Protocolo protocolo,

        @NotNull @Min(1)
        Integer tamanhoPacote,

        @NotNull
        TipoPacote tipoPacote,

        @NotNull
        TipoTrafego tipoTrafego,

        @NotBlank
        String payload,

        @Size(max = 255)
        String indicadoresMalware,

        @NotNull @DecimalMin("0.0") @DecimalMax("100.0")
        Double pontuacaoAnomalia,

        String alertas,

        @NotNull
        TipoAtaque tipoAtaque,

        @NotBlank @Size(max = 255)
        String assinaturaAtaque,

        @NotNull
        AcaoTomada acaoTomada,

        @NotNull
        NivelSeveridade nivelSeveridade,

        @NotBlank @Size(max = 255)
        String informacaoUsuario,

        @NotBlank
        String informacaoDispositivo,

        @NotBlank @Size(max = 255)
        String segmentoRede,

        @NotBlank
        String geolocalizacao,

        @Size(max = 255)
        String informacaoProxy,

        @Size(max = 255)
        String logsFirewall,

        @Size(max = 255)
        String alertasIdsIps,

        @NotBlank @Size(max = 255)
        String fonteLog
) {
    private static final String IPV4 =
            "^((25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)$";
}