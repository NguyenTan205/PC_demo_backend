package com.codegym.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    // Tạo SecretKey từ secret string
    private SecretKey getSigningKey() {
        // Secret phải đủ dài (ít nhất 256 bits = 32 bytes cho HS256)
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // Tạo JWT token
    public String generateToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(username)  // Thay setSubject() thành subject()
                .issuedAt(now)      // Thay setIssuedAt() thành issuedAt()
                .expiration(expiryDate)  // Thay setExpiration() thành expiration()
                .signWith(getSigningKey())  // Không cần chỉ định algorithm
                .compact();
    }

    // Lấy username từ token
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()  // Dùng parser() trong 0.12.x
                .verifyWith(getSigningKey())  // Thay setSigningKey() thành verifyWith()
                .build()
                .parseSignedClaims(token)  // Thay parseClaimsJws() thành parseSignedClaims()
                .getPayload();  // Thay getBody() thành getPayload()

        return claims.getSubject();
    }

    // Validate token
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
