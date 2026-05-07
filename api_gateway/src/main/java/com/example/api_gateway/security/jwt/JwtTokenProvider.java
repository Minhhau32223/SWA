package com.example.api_gateway.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class JwtTokenProvider {

    public static String generateToken(UUID userId, String privateKey, long expirationMs) {
        return Jwts.builder()
                .subject(userId.toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(getSecretKey(privateKey))
                .compact();
    }

    public static boolean validateToken(String token, String privateKey) {
        try {
            parseToken(token, privateKey);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static Claims getClaims(String token, String privateKey) {
        return parseToken(token, privateKey).getPayload();
    }

    public static UUID getUserIdFromToken(String token, String privateKey) {
        return UUID.fromString(getClaims(token, privateKey).getSubject());
    }

    private static SecretKey getSecretKey(String privateKey) {
        final byte[] keyBytes = Decoders.BASE64.decode(privateKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private static Jws<Claims> parseToken(String token, String privateKey) {
        return Jwts.parser()
                .verifyWith(getSecretKey(privateKey))
                .build()
                .parseSignedClaims(token);
    }
}