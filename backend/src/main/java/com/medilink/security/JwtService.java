package com.medilink.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Key;
import java.util.*;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration-ms}")
    private long expMs;

    private javax.crypto.SecretKey key() { return (javax.crypto.SecretKey) Keys.hmacShaKeyFor(secret.getBytes()); }

    public String generate(UUID userId, UUID tenantId, String role, String email) {
        Map<String,Object> claims = new HashMap<>();
        claims.put("tenantId", tenantId == null ? null : tenantId.toString());
        claims.put("role", role);
        claims.put("email", email);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userId.toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expMs))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith((javax.crypto.SecretKey) key()).build().parseSignedClaims(token).getPayload();
    }

    public boolean valid(String token) {
        try { parse(token); return true; } catch (Exception e) { return false; }
    }
}
