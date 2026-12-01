package com.masuda.api.controller;

import com.masuda.api.dto.AtaqueResponse;
import com.masuda.api.service.AtaqueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ataques")
public class AtaqueController {

    private final AtaqueService service;

    public AtaqueController(AtaqueService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public AtaqueResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }
}

