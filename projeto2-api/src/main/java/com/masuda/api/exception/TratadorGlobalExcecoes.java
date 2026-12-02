package com.masuda.api.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Locale;
import java.util.stream.Collectors;

@RestControllerAdvice
public class TratadorGlobalExcecoes extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorGlobalExcecoes.class);

    private final MessageSource mensagens;

    public TratadorGlobalExcecoes(MessageSource mensagens) {
        this.mensagens = mensagens;
    }

    private String msg(String chave, Locale locale, Object... args) {
        return mensagens.getMessage(chave, args, locale);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail naoEncontrado(RecursoNaoEncontradoException ex, Locale locale) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                msg(ex.getChave(), locale, ex.getArgs()));
        pd.setTitle(msg("titulo.nao.encontrado", locale));
        return pd;
    }

    @ExceptionHandler(ConflitoException.class)
    ProblemDetail conflito(ConflitoException ex, Locale locale) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                msg(ex.getChave(), locale, ex.getArgs()));
        pd.setTitle(msg("titulo.conflito", locale));
        return pd;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ProblemDetail tipoInvalido(MethodArgumentTypeMismatchException ex, Locale locale) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                msg("erro.parametro.invalido", locale, ex.getName(), String.valueOf(ex.getValue())));
        pd.setTitle(msg("titulo.parametro.invalido", locale));
        return pd;
    }

    @ExceptionHandler(PropertyReferenceException.class)
    ProblemDetail ordenacaoInvalida(PropertyReferenceException ex, Locale locale) {
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                msg("erro.ordenacao.invalida", locale, ex.getPropertyName()));
        pd.setTitle(msg("titulo.ordenacao.invalida", locale));
        return pd;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle(msg("titulo.dados.invalidos", locale));
        pd.setProperty("erros", ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField,
                        e -> mensagemDoCampo(e, locale), (a, b) -> a)));
        return ResponseEntity.badRequest().body(pd);
    }

    private String mensagemDoCampo(FieldError e, Locale locale) {
        if (e.isBindingFailure()) {
            return msg("validacao.valor.invalido", locale);
        }
        return String.valueOf(e.getDefaultMessage());
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail inesperado(Exception ex, Locale locale) throws Exception {
        if (ex instanceof AccessDeniedException || ex instanceof AuthenticationException) {
            throw ex;
        }
        log.error("Erro inesperado", ex);
        var pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                msg("erro.interno", locale));
        pd.setTitle(msg("titulo.erro.interno", locale));
        return pd;
    }
}