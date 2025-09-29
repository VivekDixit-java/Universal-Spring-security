package com.universal.security.jwt.algorithms;

import com.universal.security.properties.UniversalSecurityProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "universal.security.jwt",
    name = "algorithm",
    havingValue = "HS256",
    matchIfMissing = true
)
public class HSA256Algorithm implements TokenAlgorithm {
    
    private final UniversalSecurityProperties properties;
    
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
    }
    
    @Override
    public String generateToken(String subject, String authorities, Date expiration) {
        return Jwts.builder()
            .setSubject(subject)
            .claim("authorities", authorities)
            .setIssuedAt(new Date())
            .setExpiration(expiration)
            .setIssuer(properties.getJwt().getIssuer())
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
    }
    
    @Override
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
}