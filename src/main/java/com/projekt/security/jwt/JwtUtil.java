package com.projekt.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * Erstellt und prüft JSON Web Tokens (JWT).
 * <p>
 * Der Signaturschlüssel kommt aus der Umgebungsvariable JWT_SECRET (mindestens 32 Zeichen).
 * Ist keine gesetzt, wird beim Start ein zufälliger Schlüssel erzeugt – praktisch für die
 * lokale Entwicklung, dann sind Tokens aber nach jedem Neustart ungültig.
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);
    private static final String ROLE_CLAIM = "role";

    private final Key key;
    private final long expirationMs;

    public JwtUtil(@Value("${app.jwt.secret:}") String secret,
                   @Value("${app.jwt.expiration-ms:86400000}") long expirationMs) {
        this.expirationMs = expirationMs;
        if (secret == null || secret.isBlank()) {
            log.warn("JWT_SECRET ist nicht gesetzt – es wird ein zufälliger Schlüssel verwendet (nur für die Entwicklung geeignet).");
            this.key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        } else {
            byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
            if (bytes.length < 32) {
                throw new IllegalStateException("JWT_SECRET muss mindestens 32 Zeichen lang sein.");
            }
            this.key = Keys.hmacShaKeyFor(bytes);
        }
    }

    /**
     * Erzeugt ein Token für den Benutzer mit seiner Rolle (z. B. "ADMIN").
     */
    public String generateToken(String username, String role) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .claim(ROLE_CLAIM, role)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expirationMs))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Liest den Benutzernamen aus einem gültigen Token.
     *
     * @throws JwtException wenn das Token ungültig oder abgelaufen ist
     */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
