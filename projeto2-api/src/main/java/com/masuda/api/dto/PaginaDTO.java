package com.masuda.api.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaDTO<T>(List<T> conteudo, int pagina, int tamanho,
                           long totalElementos, int totalPaginas) {
    public static <T> PaginaDTO<T> de(Page<T> p) {
        return new PaginaDTO<>(p.getContent(), p.getNumber(), p.getSize(),
                p.getTotalElements(), p.getTotalPages());
    }
}