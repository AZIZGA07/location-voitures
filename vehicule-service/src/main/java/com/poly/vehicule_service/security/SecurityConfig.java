package com.poly.vehicule_service.security;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Regles d'acces HTTP du service
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Active @PreAuthorize dans les controleurs
@AllArgsConstructor
public class SecurityConfig {

    private final JwtService jwtService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Le catalogue est public : on regarde les voitures sans compte
                        .requestMatchers(HttpMethod.GET, "/vehicules/**", "/categories/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Kubernetes (probes) et Prometheus n'ont pas de jeton
                        .requestMatchers("/actuator/health/**", "/actuator/prometheus").permitAll()
                        // Tout le reste demande un jeton valide
                        .anyRequest().authenticated()
                )
                // Notre garde passe avant le controle des regles ci-dessus
                .addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
