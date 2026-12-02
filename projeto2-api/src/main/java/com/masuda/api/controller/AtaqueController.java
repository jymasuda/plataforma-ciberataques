package com.masuda.api.controller;

import com.masuda.api.dto.AtaqueRequest;
import com.masuda.api.dto.AtaqueResponse;
import com.masuda.api.dto.FiltroAtaque;
import com.masuda.api.dto.PaginaDTO;
import com.masuda.api.service.AtaqueService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ataques")
public class AtaqueController {

    private final AtaqueService service;

    public AtaqueController(AtaqueService service) {
        this.service = service;
    }

    @GetMapping
    public PaginaDTO<AtaqueResponse> listar(FiltroAtaque filtro,
                                            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listar(filtro, pageable);
    }

    @GetMapping("/{id}")
    public AtaqueResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<AtaqueResponse> criar(@Valid @RequestBody AtaqueRequest corpo) {
        AtaqueResponse criado = service.criar(corpo);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(local).body(criado);
    }

    @PutMapping("/{id}")
    public AtaqueResponse atualizar(@PathVariable Long id,
                                    @Valid @RequestBody AtaqueRequest corpo) {
        return service.atualizar(id, corpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}

