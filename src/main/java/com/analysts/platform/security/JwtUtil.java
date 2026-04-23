package com.analysts.platform.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

public class JwtUtil {

    private final SecretKey key;
    private static final long EXPIRATION_MS = 24L * 60 * 60 * 1000;

    public JwtUtil(String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Генерирует JWT-токен с идентификатором и именем пользователя, действительный 24 часа.
     *
     * @param userId   идентификатор пользователя, помещаемый в поле {@code sub}
     * @param username имя пользователя, помещаемое в claim {@code username}
     * @return подписанный компактный JWT-токен
     */
    public String generateToken(UUID userId, String username) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim("username", username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(key)
                .compact();
    }

    /**
     * Проверяет подпись токена и возвращает идентификатор пользователя из subject-поля.
     *
     * @param token JWT-токен в компактной форме
     * @return идентификатор пользователя из поля {@code sub}
     * @throws io.jsonwebtoken.JwtException если токен недействителен или подпись не совпадает
     */
    public UUID validateAndGetUserId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return UUID.fromString(claims.getSubject());
    }
}
