package com.poly.auth_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

// Regles d'acces HTTP du service
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Pas de cookie de session, donc pas de risque CSRF
                .csrf(csrf -> csrf.disable())
                // Stateless : le serveur ne garde aucune session
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public : pour avoir un jeton, il faut pouvoir appeler login sans jeton
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Kubernetes (probes) et Prometheus n'ont pas de jeton
                        .requestMatchers("/actuator/health/**", "/actuator/prometheus").permitAll()
                        // Tout le reste est ferme
                        .anyRequest().authenticated()
                )
                .build();
    }
}
