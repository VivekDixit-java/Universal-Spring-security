package com.universal.security.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.List;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "universal.security")
public class UniversalSecurityProperties {
    
    private boolean enabled = true;
    private AuthType authType = AuthType.JWT;
    private Jwt jwt = new Jwt();
    private OAuth2 oauth2 = new OAuth2();
    private Cors cors = new Cors();
    private List<String> publicUrls = List.of("/api/auth/**", "/public/**");
    private List<String> securedUrls = List.of("/api/**");
    
    public enum AuthType {
        JWT, OAUTH2, BASIC, MIXED
    }
    
    public enum Algorithm {
        HS256, RS256
    }
    
    @Data
    public static class Jwt {
        private String secret = "defaultSecretKeyThatShouldBeChangedInProduction";
        private Algorithm algorithm = Algorithm.HS256;
        private long expiration = 86400000; // 24 hours
        private long refreshExpiration = 604800000; // 7 days
        private String header = "Authorization";
        private String prefix = "Bearer ";
        private String issuer = "universal-security";
        private RsaKeys rsaKeys = new RsaKeys();
    }
    
    @Data
    public static class RsaKeys {
        private String publicKey;
        private String privateKey;
        private boolean autoGenerate = true;
    }
    
    @Data
    public static class OAuth2 {
        private Map<String, Provider> providers;
        private String defaultSuccessUrl = "/";
        private String defaultFailureUrl = "/login?error=true";
    }
    
    @Data
    public static class Provider {
        private String clientId;
        private String clientSecret;
        private String scope;
        private String authorizationUri;
        private String tokenUri;
        private String userInfoUri;
    }
    
    @Data
    public static class Cors {
        private boolean enabled = true;
        private List<String> allowedOrigins = List.of("*");
        private List<String> allowedMethods = List.of("GET", "POST", "PUT", "DELETE", "OPTIONS");
        private List<String> allowedHeaders = List.of("*");
        private boolean allowCredentials = true;
        private long maxAge = 3600;
    }
}