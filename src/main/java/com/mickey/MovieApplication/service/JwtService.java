package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.dto.LoginRequest;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    @Value("${app.jwt.secret}")
    String Secret;
    @Value("${app.jwt.expiration}")
    Long expirationIn;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(Secret.getBytes());
    }

    public String generateToken(LoginRequest request) {
        return Jwts.builder()
                   .subject(request.username())
                   .issuedAt(new Date(System.currentTimeMillis()))
                   .expiration(new Date(System.currentTimeMillis() + expirationIn))
                   .signWith(getSecretKey())
                   .compact();

    }


    public String extractUsername(String token) {
        return Jwts.parser()
                   .verifyWith(getSecretKey())
                   .build()
                   .parseSignedClaims(token)
                   .getPayload()
                   .getSubject();

    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        Claims claims = Jwts.parser()
                            .verifyWith(getSecretKey())
                            .build()
                            .parseSignedClaims(token)
                            .getPayload();

        return claims.getSubject().equals(userDetails.getUsername())
                && !claims.getExpiration().before(new Date());
    }

}
