package com.example.randevu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

import java.util.Locale;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity, SecurityContextRepository repository) throws Exception {
        httpSecurity.authorizeHttpRequests(a -> a
                        /* Giriş Yapmadan Erişilebilen Yerler + Personel Takip Ekranı */
                        .requestMatchers("/login", "/login/**", "/css/**", "/fonts/**", "/error",
                                "/js/**", "/img/**", "/icons/**", "/personel/**").permitAll()
                        /* Geriye Kalan Her Giriş Hasta Rolü İster */
                        .anyRequest().hasRole("HASTA"))
                /* Giriş Yapmamış Birisi Korumalı Sayfaya Girerse Logine At */
                .exceptionHandling(e -> e.authenticationEntryPoint(
                        new LoginUrlAuthenticationEntryPoint("/login")
                ))
                .securityContext(c -> c.securityContextRepository(repository))
                .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))
                .logout(l -> l
                        .logoutUrl("/cikis")
                        .logoutSuccessUrl("/login?cikis")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID"));

        return httpSecurity.build();
    }

    @Bean
    public LocaleResolver localeResolver() {
        return new FixedLocaleResolver(Locale.forLanguageTag("tr-TR"));
    }
}