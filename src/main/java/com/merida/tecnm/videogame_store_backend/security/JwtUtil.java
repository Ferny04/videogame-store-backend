package com.merida.tecnm.videogame_store_backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {

    private static final String ISSUER = "videogame-store-backend";
    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(30);

    private final SecretKey signingKey;
    private final JwtParser parser;

    public JwtUtil(@Value("${JWT_SECRET:}") String secret) {
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(secret);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("JWT_SECRET must be encoded in Base64");
        }

        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET must contain at least 32 random bytes encoded in Base64");
        }

        signingKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        parser = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(ISSUER)
                .build();
    }

    public String generateToken(String username) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(ISSUER)
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(TOKEN_LIFETIME)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public String getUsername(String token) {
        Jws<Claims> signedToken = parser.parseSignedClaims(token);
        if (!Jwts.SIG.HS256.getId().equals(signedToken.getHeader().getAlgorithm())) {
            throw new MalformedJwtException("JWT must use HS256");
        }
        Claims claims = signedToken.getPayload();
        String username = claims.getSubject();
        if (claims.getExpiration() == null || username == null || username.isBlank()) {
            throw new MalformedJwtException("JWT requires a subject and an expiration");
        }
        return username;
    }
}
