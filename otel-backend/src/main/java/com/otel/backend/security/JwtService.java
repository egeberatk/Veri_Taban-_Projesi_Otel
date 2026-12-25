package com.otel.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String tokenOlustur(String email, String rol) {
        return Jwts.builder()
                .subject(email)
                .claim("rol", rol)
                .issuedAt(new Date())
                .expiration(new Date(
                        System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    private Claims bilgileriGetir(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String emailGetir(String token) {
        return bilgileriGetir(token).getSubject();
    }

    public String rolGetir(String token) {
        return bilgileriGetir(token).get("rol", String.class);
    }

    public boolean tokenGecerliMi(String token) {
    try {
        return bilgileriGetir(token)
                .getExpiration()
                .after(new Date());
    } catch (Exception e) {
        System.out.println("JWT HATASI: " + e.getMessage());
        return false;
    }
}
}