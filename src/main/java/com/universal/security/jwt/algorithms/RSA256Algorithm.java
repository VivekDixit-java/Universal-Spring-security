package com.universal.security.jwt.algorithms;

import com.universal.security.properties.UniversalSecurityProperties;
import com.universal.security.utils.KeyGenerator;
import io.jsonwebtoken.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "universal.security.jwt",
    name = "algorithm",
    havingValue = "RS256"
)
public class RSA256Algorithm implements TokenAlgorithm {
    
    private final UniversalSecurityProperties properties;
    private PrivateKey privateKey;
    private PublicKey publicKey;
    
    @PostConstruct
    public void init() throws Exception {
        if (properties.getJwt().getRsaKeys().isAutoGenerate()) {
            KeyPair keyPair = KeyGenerator.generateRSAKeyPair();
            this.privateKey = keyPair.getPrivate();
            this.publicKey = keyPair.getPublic();
            log.info("RSA keys auto-generated successfully");
        } else {
            this.privateKey = loadPrivateKey(properties.getJwt().getRsaKeys().getPrivateKey());
            this.publicKey = loadPublicKey(properties.getJwt().getRsaKeys().getPublicKey());
        }
    }
    
    private PrivateKey loadPrivateKey(String key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(key);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory factory = KeyFactory.getInstance("RSA");
        return factory.generatePrivate(spec);
    }
    
    private PublicKey loadPublicKey(String key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(key);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory factory = KeyFactory.getInstance("RSA");
        return factory.generatePublic(spec);
    }
    
    @Override
    public String generateToken(String subject, String authorities, Date expiration) {
        return Jwts.builder()
            .setSubject(subject)
            .claim("authorities", authorities)
            .setIssuedAt(new Date())
            .setExpiration(expiration)
            .setIssuer(properties.getJwt().getIssuer())
            .signWith(privateKey, SignatureAlgorithm.RS256)
            .compact();
    }
    
    @Override
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(publicKey)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
}