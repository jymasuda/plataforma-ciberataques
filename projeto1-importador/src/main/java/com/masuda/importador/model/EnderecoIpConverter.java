package com.masuda.importador.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EnderecoIpConverter implements AttributeConverter<EnderecoIp, String> {
    @Override
    public String convertToDatabaseColumn(EnderecoIp ip) {
        return ip == null ? null : ip.valor();
    }

    @Override
    public EnderecoIp convertToEntityAttribute(String texto) {
        return texto == null ? null : new EnderecoIp(texto);
    }
}
