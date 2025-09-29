package com.universal.security.service;

import com.universal.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenValidationService {
    
    private final JwtTokenProvider tokenProvider;
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<String, Long> tokenExpiryMap = new ConcurrentHashMap<>();
    
    public boolean isTokenValid(String token) {
        if (blacklistedTokens.contains(token)) {
            log.debug("Token is blacklisted: {}", token);
            return false;
        }
        
        return tokenProvider.validateToken(token);
    }
    
    public void blacklistToken(String token) {
        blacklistedTokens.add(token);
        log.info("Token blacklisted: {}", token);
    }
    
    public void removeExpiredTokens() {
        long currentTime = System.currentTimeMillis();
        tokenExpiryMap.entrySet().removeIf(entry -> entry.getValue() < currentTime);
        log.debug("Expired tokens removed from cache");
    }
    
    public boolean isTokenBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }
}