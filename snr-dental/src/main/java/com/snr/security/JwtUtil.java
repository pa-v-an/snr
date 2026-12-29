package com.snr.security;

import com.snr.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;

/** Creates and reads JWT login tokens. */
@Component
public class JwtUtil {
    private static final long EIGHT_HOURS = 8 * 60 * 60 * 1000L;
    private final SecretKey key;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateToken(User user) {
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .expiration(new Date(System.currentTimeMillis() + EIGHT_HOURS))
                .signWith(key)
                .compact();
    }

    /** Throws JwtException if the token is fake or expired. */
    public Claims readToken(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
