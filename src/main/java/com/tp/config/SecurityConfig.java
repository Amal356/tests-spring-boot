package com.tp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Exercice 7 — Configuration Spring Security
 * Ajoute les headers de sécurité HTTP pour corriger les alertes OWASP ZAP.
 *
 * Headers configurés :
 * - Content-Security-Policy : interdit le chargement de ressources externes
 * - X-Frame-Options DENY    : protection contre le clickjacking
 * - HSTS                    : force HTTPS pour 1 an
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                // Headers de sécurité HTTP (correction alertes ZAP)
                .headers(h -> h
                        .contentSecurityPolicy(csp ->
                                csp.policyDirectives("default-src 'self'"))
                        .frameOptions(fo -> fo.deny())
                        .httpStrictTransportSecurity(hsts ->
                                hsts.includeSubDomains(true)
                                    .maxAgeInSeconds(31536000))
                )
                // Autoriser toutes les requêtes (API publique pour le TP)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // Désactiver CSRF pour l'API REST
                .csrf(csrf -> csrf.disable())
                .build();
    }
}
