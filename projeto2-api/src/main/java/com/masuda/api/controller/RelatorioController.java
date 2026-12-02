package com.masuda.api.controller;

import com.masuda.api.dto.RelatorioResponse;
import com.masuda.api.model.Relatorio;
import com.masuda.api.service.RelatorioService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.nio.file.Path;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RelatorioResponse> solicitar() {
        Relatorio r = service.solicitar();
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(r.id()).toUri();
        return ResponseEntity.accepted().location(local).body(RelatorioResponse.de(r));  // 202
    }

    @GetMapping("/{id}")
    public RelatorioResponse buscar(@PathVariable UUID id) {
        return RelatorioResponse.de(service.buscar(id));
    }

    @GetMapping("/{id}/arquivo")
    public ResponseEntity<Resource> baixar(@PathVariable UUID id) {
        Path arquivo = service.arquivoPronto(id);                 // 409 se não estiver pronto
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("relatorio-" + id + ".csv").build().toString())
                .body(new FileSystemResource(arquivo));
    }
}