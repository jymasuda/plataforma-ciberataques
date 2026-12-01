package com.masuda.importador.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PortaConverter implements AttributeConverter<Porta, Integer> {
    @Override
    public Integer convertToDatabaseColumn(Porta porta) {
        return porta == null ? null : porta.valor();
    }

    @Override
    public Porta convertToEntityAttribute(Integer valor) {
        return valor == null ? null : new Porta(valor);
    }
}