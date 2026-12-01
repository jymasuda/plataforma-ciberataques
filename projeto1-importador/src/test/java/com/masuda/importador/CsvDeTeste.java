package com.masuda.importador;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class CsvDeTeste {

    private static final List<String> COLUNAS = List.of(
            "Timestamp", "Source IP Address", "Destination IP Address", "Source Port",
            "Destination Port", "Protocol", "Packet Length", "Packet Type", "Traffic Type",
            "Payload Data", "Malware Indicators", "Anomaly Scores", "Alerts/Warnings",
            "Attack Type", "Attack Signature", "Action Taken", "Severity Level",
            "User Information", "Device Information", "Network Segment", "Geo-location Data",
            "Proxy Information", "Firewall Logs", "IDS/IPS Alerts", "Log Source");

    private static final String[] PADRAO = {
            "2023-05-30 06:33:58", "103.216.15.12", "84.9.164.252", "31225",
            "17616", "ICMP", "503", "Data", "HTTP",
            "payload padrao", "IoC Detected", "28.67", "Alert Triggered",
            "Malware", "Known Pattern B", "Logged", "Low",
            "Reyansh Dugal", "Mozilla/5.0 (Windows NT 6.2)", "Segment A", "Jamshedpur, Sikkim",
            "150.9.97.135", "Log Data", "Alert Data", "Server"};

    public static final String CABECALHO = String.join(",", COLUNAS);

    private CsvDeTeste() {
    }

    public static Map<String, String> valores() {
        Map<String, String> v = new LinkedHashMap<>();
        for (int i = 0; i < COLUNAS.size(); i++) {
            v.put(COLUNAS.get(i), PADRAO[i]);
        }
        return v;
    }

    public static String linha(Map<String, String> v) {
        return COLUNAS.stream().map(c -> escapar(v.get(c))).collect(Collectors.joining(","));
    }

    public static String linhaValida(String payload) {
        Map<String, String> v = valores();
        v.put("Payload Data", payload);
        return linha(v);
    }

    public static Path escrever(Path diretorio, String... linhas) throws IOException {
        Path arquivo = diretorio.resolve("teste.csv");
        String conteudo = CABECALHO + "\n" + String.join("\n", linhas) + "\n";
        return Files.writeString(arquivo, conteudo, StandardCharsets.UTF_8);
    }

    public static CSVRecord registro(String linha) throws IOException {
        CSVFormat formato = CSVFormat.DEFAULT.builder()
                .setHeader().setSkipHeaderRecord(true).setTrim(true).get();
        try (CSVParser parser = formato.parse(new StringReader(CABECALHO + "\n" + linha))) {
            return parser.getRecords().get(0);
        }
    }

    private static String escapar(String s) {
        return (s.contains(",") || s.contains("\""))
                ? "\"" + s.replace("\"", "\"\"") + "\""
                : s;
    }
}