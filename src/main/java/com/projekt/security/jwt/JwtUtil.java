package com.projekt.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // Geheimschlüssel (sicher aufbewahren, mindestens 256-bit)
    private final Key key = Keys.hmacShaKeyFor("MeinSuperGeheimerSchluesselFürJwt1234567890".getBytes());

    // Gültigkeit des Tokens: z.B. 1 Tag
    private final long expirationMs = 24 * 60 * 60 * 1000;

    // Token erzeugen mit Benutzername + Rolle
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key)
                .compact();
    }

    // Benutzername aus dem Token lesen
    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    // Rolle aus dem Token lesen
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // Token prüfen (Signatur + Ablaufdatum)
    public boolean isValid(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    // Claims extrahieren
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

