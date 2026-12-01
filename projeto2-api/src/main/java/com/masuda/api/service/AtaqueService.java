package com.masuda.api.service;

import com.masuda.api.dto.AtaqueResponse;
import com.masuda.api.exception.RecursoNaoEncontradoException;
import com.masuda.api.repository.AtaqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtaqueService {

    private final AtaqueRepository repository;

    public AtaqueService(AtaqueRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public AtaqueResponse buscarPorId(Long id) {
        return repository.findById(id)
                .map(AtaqueResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ataque com ID " + id + " não encontrado."));
    }
}