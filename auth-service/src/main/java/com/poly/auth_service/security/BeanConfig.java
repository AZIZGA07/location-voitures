package com.poly.auth_service.security;

import com.poly.auth_service.entities.AppUser;
import com.poly.auth_service.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Les 4 composants qui verifient un login
@Configuration
@AllArgsConstructor
public class BeanConfig {

    private final UserRepository userRepository;

    // 1. Le guichet : recoit la demande de login et la confie au provider
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // 2. L'executant : cherche l'utilisateur puis compare les mots de passe
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // 3. L'acces a la base : traduit notre AppUser en UserDetails, le format de Spring Security
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            AppUser appUser = userRepository.findByUsername(username);
            if (appUser == null) {
                throw new UsernameNotFoundException("Utilisateur non trouve");
            }
            return new User(
                    appUser.getUsername(),
                    appUser.getPassword(),
                    appUser.getRoles().stream()
                            .map(role -> new SimpleGrantedAuthority(role.getNom()))
                            .toList()
            );
        };
    }

    // 4. L'outil BCrypt : hache les mots de passe et les compare
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
