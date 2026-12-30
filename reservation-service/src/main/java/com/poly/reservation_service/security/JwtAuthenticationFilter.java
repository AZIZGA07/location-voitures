package com.poly.reservation_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// Le garde : passe avant le controleur, une fois par requete
// Pas de @Component : c'est SecurityConfig qui le cree et le place dans la chaine
@AllArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1. Chercher le jeton dans l'en-tete "Authorization: Bearer <jeton>"
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            // Pas de jeton : on laisse passer comme anonyme, SecurityConfig decidera
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 2. Verifier la signature et l'expiration, puis lire le contenu
            Claims claims = jwtService.extractAllClaims(header.substring(7)); // 7 = longueur de "Bearer "
            List<String> roles = claims.get("roles", List.class);

            // 3. Dire a Spring Security qui est connecte et avec quels roles (sans acces a la base)
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(
                            claims.getSubject(), null, AuthorityUtils.createAuthorityList(roles)));
        } catch (JwtException | IllegalArgumentException e) {
            // Jeton falsifie, expire ou mal forme : 401 et on s'arrete la
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Jeton JWT invalide ou expire");
            return;
        }

        // 4. Continuer vers la suite de la chaine, puis le controleur
        filterChain.doFilter(request, response);
    }
}
