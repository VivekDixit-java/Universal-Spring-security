package com.universal.security.jwt.algorithms;

import io.jsonwebtoken.Claims;
import java.util.Date;

public interface TokenAlgorithm {
    String generateToken(String subject, String authorities, Date expiration);
    Claims parseToken(String token);
}