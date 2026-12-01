package com.masuda.importador.csv;

import com.masuda.importador.excecao.ConversaoException;
import com.masuda.importador.model.*;
import org.apache.commons.csv.CSVRecord;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

public class ConversorAtaque {

    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AtaqueCibernetico converter(CSVRecord registro) {
        if (!registro.isConsistent()) {
            throw new ConversaoException("(linha inteira)", null,
                    "número de colunas diferente do cabeçalho", null);
        }
        try {
            return new AtaqueCibernetico(
                    HashRegistro.calcular(registro),
                    ler(registro, "Timestamp", v -> LocalDateTime.parse(v, FORMATO_DATA)),
                    ler(registro, "Source IP Address", EnderecoIp::new),
                    ler(registro, "Destination IP Address", EnderecoIp::new),
                    ler(registro, "Source Port", v -> new Porta(Integer.parseInt(v))),
                    ler(registro, "Destination Port", v -> new Porta(Integer.parseInt(v))),
                    ler(registro, "Protocol", Protocolo::deCsv),
                    ler(registro, "Packet Length", Integer::parseInt),
                    ler(registro, "Packet Type", TipoPacote::deCsv),
                    ler(registro, "Traffic Type", TipoTrafego::deCsv),
                    registro.get("Payload Data"),
                    textoOuNulo(registro, "Malware Indicators"),
                    ler(registro, "Anomaly Scores", Double::parseDouble),
                    textoOuNulo(registro, "Alerts/Warnings"),
                    ler(registro, "Attack Type", TipoAtaque::deCsv),
                    registro.get("Attack Signature"),
                    ler(registro, "Action Taken", AcaoTomada::deCsv),
                    ler(registro, "Severity Level", NivelSeveridade::deCsv),
                    registro.get("User Information"),
                    registro.get("Device Information"),
                    registro.get("Network Segment"),
                    registro.get("Geo-location Data"),
                    textoOuNulo(registro, "Proxy Information"),
                    textoOuNulo(registro, "Firewall Logs"),
                    textoOuNulo(registro, "IDS/IPS Alerts"),
                    registro.get("Log Source"));
        } catch (IllegalArgumentException e) {
            throw new ConversaoException("(registro)", null, e.getMessage(), e);
        }
    }

    private <T> T ler(CSVRecord registro, String coluna, Function<String, T> conversor) {
        String valor = registro.get(coluna);
        try {
            return conversor.apply(valor);
        } catch (RuntimeException e) {
            throw new ConversaoException(coluna, valor, e.getMessage(), e);
        }
    }

    private String textoOuNulo(CSVRecord registro, String coluna) {
        String valor = registro.get(coluna);
        return (valor == null || valor.isBlank()) ? null : valor;
    }
}

