package com.universal.security.jwt;

import com.universal.security.jwt.algorithms.TokenAlgorithm;
import com.universal.security.properties.UniversalSecurityProperties;
import io.jsonwebtoken.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {
    
    private final UniversalSecurityProperties properties;
    private final TokenAlgorithm tokenAlgorithm;
    
    public String generateToken(Authentication authentication) {
        String username = authentication.getName();
        Date expiryDate = new Date(System.currentTimeMillis() + properties.getJwt().getExpiration());
        
        String authorities = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.joining(","));
        
        return tokenAlgorithm.generateToken(username, authorities, expiryDate);
    }
    
    public String generateRefreshToken(String username) {
        Date expiryDate = new Date(System.currentTimeMillis() + properties.getJwt().getRefreshExpiration());
        return tokenAlgorithm.generateToken(username, "", expiryDate);
    }
    
    public String getUsernameFromToken(String token) {
        Claims claims = tokenAlgorithm.parseToken(token);
        return claims.getSubject();
    }
    
    public boolean validateToken(String token) {
        try {
            tokenAlgorithm.parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
}