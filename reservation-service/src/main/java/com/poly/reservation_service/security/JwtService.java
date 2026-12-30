package com.poly.reservation_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

// Verifie et lit les jetons. Il n'en fabrique pas : c'est le travail de auth-service
@Service
public class JwtService {

    @Value("${spring.app.secretkey}")
    private String secretKey;

    // Lance une JwtException si la signature est fausse ou si le jeton est expire
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Transforme la cle texte (Base64) en objet SecretKey
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
