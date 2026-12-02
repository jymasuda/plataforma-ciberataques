package com.masuda.api.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.LocaleResolver;
import java.io.IOException;
import java.util.Locale;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {



    @Bean
    SecurityFilterChain filtros(HttpSecurity http, MessageSource mensagens, LocaleResolver resolvedor) throws Exception {

        AuthenticationEntryPoint entrada = (req, res, ex) ->
                escrever(res, 401, mensagens, resolvedor.resolveLocale(req),
                        "seguranca.401.titulo", "seguranca.401.detalhe");

        AccessDeniedHandler negado = (req, res, ex) ->
                escrever(res, 403, mensagens, resolvedor.resolveLocale(req),
                        "seguranca.403.titulo", "seguranca.403.detalhe");
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/app.js", "/estilo.css", "/favicon.ico",
                                "/api/ping", "/v3/api-docs/**",
                                "/swagger-ui.html", "/swagger-ui/**").permitAll()
                        .requestMatchers("/api/relatorios/**", "/api/estatisticas/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(entrada)
                        .accessDeniedHandler(negado))
                .httpBasic(b -> b.authenticationEntryPoint(entrada));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService usuarios(PasswordEncoder encoder,
                                @Value("${app.seguranca.senha-admin}") String senhaAdmin,
                                @Value("${app.seguranca.senha-usuario}") String senhaUsuario) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password(encoder.encode(senhaAdmin)).roles("ADMIN").build(),
                User.withUsername("user").password(encoder.encode(senhaUsuario)).roles("USER").build());
    }

    private static void escrever(HttpServletResponse res, int status, MessageSource mensagens,
                                 Locale locale, String chaveTitulo, String chaveDetalhe)
            throws IOException {
        String titulo = mensagens.getMessage(chaveTitulo, null, locale);
        String detalhe = mensagens.getMessage(chaveDetalhe, null, locale);

        res.setStatus(status);
        res.setContentType("application/problem+json;charset=UTF-8");
        res.getWriter().write("{\"title\":\"" + json(titulo) + "\",\"status\":" + status
                + ",\"detail\":\"" + json(detalhe) + "\"}");
    }

    private static String json(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}