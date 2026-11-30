package com.ept.ecommerce.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;







@Service
public class JwtService {

    private final String secretBase64;
    private final long ttlSeconds;
    private SecretKey signingKey;

    public JwtService(@Value("${app.jwt.secret-base64}") String secretBase64,
                       @Value("${app.jwt.ttl-seconds:900}") long ttlSeconds) {
        this.secretBase64 = secretBase64;
        this.ttlSeconds = ttlSeconds;
    }

    @PostConstruct
    public void init() {
        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(secretBase64);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "JWT_SECRET_BASE64 n'est pas une valeur Base64 valide.", ex);
        }
        if (decoded.length < 32) {
            throw new IllegalStateException(
                    "JWT_SECRET_BASE64 doit decoder vers au moins 32 octets (256 bits). "
                            + "Une phrase ou une chaine de 32 caracteres choisie a la main ne convient pas : "
                            + "generez une valeur aleatoire puis encodez-la en Base64.");
        }
        this.signingKey = Keys.hmacShaKeyFor(decoded);
    }

    public long getTtlSeconds() {
        return ttlSeconds;
    }

    
    public String generateToken(Long userId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + ttlSeconds * 1000);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    




    public Long parseAndValidate(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        try {
            return Long.valueOf(claims.getSubject());
        } catch (NumberFormatException ex) {
            throw new JwtException("Sujet du token invalide");
        }
    }

    
    public static boolean isExpired(RuntimeException ex) {
        return ex instanceof ExpiredJwtException;
    }
}
