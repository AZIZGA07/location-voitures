package com.poly.auth_service.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

// Fabrique et signe les jetons JWT
@Service
public class JwtService {

    // Valeurs lues dans application.properties
    @Value("${spring.app.secretkey}")
    private String secretKey;

    @Value("${spring.app.expiration}")
    private long expiration;

    public String generateToken(UserDetails user) {
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        long maintenant = System.currentTimeMillis();

        return Jwts.builder()
                .claim("roles", roles)                          // ses roles
                .subject(user.getUsername())                    // qui est-ce ?
                .issuedAt(new Date(maintenant))                 // date de creation
                .expiration(new Date(maintenant + expiration))  // date de fin
                .signWith(getSigningKey())                      // le cachet du serveur
                .compact();                                     // header.payload.signature
    }

    // Transforme la cle texte (Base64) en objet SecretKey
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
