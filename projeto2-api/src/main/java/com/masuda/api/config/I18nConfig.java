package com.masuda.api.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;


import java.util.List;
import java.util.Locale;

@Configuration
public class I18nConfig {
    @Bean
    LocaleResolver localeResolver() {
        var resolver = new AcceptHeaderLocaleResolver();
        resolver.setSupportedLocales(List.of(Locale.forLanguageTag("pt-BR"), Locale.ENGLISH));
        resolver.setDefaultLocale(Locale.forLanguageTag("pt-BR"));
        return resolver;
    }
}