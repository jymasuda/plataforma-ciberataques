package com.masuda.api.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class SessaoController {

    @GetMapping("/me")
    public Map<String, Object> eu(Authentication autenticacao) {
        return Map.of(
                "usuario", autenticacao.getName(),
                "perfis", autenticacao.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList());
    }
}