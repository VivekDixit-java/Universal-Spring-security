# Universal Spring Security Library

A zero-code, plug-and-play Spring Security solution for Spring Boot applications.

## Features

✅ **Zero Configuration Required** - Works out of the box  
✅ **Multiple Authentication Types** - JWT, OAuth2, Basic, or Mixed  
✅ **Dual Algorithm Support** - HS256 and RS256 for JWT  
✅ **OAuth2 Integration** - Pre-configured for Google, GitHub, Facebook  
✅ **Auto RSA Key Generation** - Automatic key generation for RS256  
✅ **CORS Support** - Configurable cross-origin resource sharing  
✅ **Method-Level Security** - Fine-grained access control  
✅ **Token Blacklisting** - Built-in token revocation  
✅ **Spring Boot Native** - Follows Spring Boot conventions  

## Quick Start

### 1. Add Dependency

```xml
<dependency>
    <groupId>com.universal</groupId>
    <artifactId>universal-spring-security</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. Enable Security

```java
@SpringBootApplication
@EnableUniversalSecurity
public class YourApplication {
    public static void main(String[] args) {
        SpringApplication.run(YourApplication.class, args);
    }
}
```

### 3. Configure (Optional)

```yaml
universal:
  security:
    auth-type: JWT
    jwt:
      algorithm: RS256
```

That's it! Your application now has enterprise-grade security.

## Configuration Options

### JWT with HS256
```yaml
universal:
  security:
    auth-type: JWT
    jwt:
      algorithm: HS256
      secret: ${JWT_SECRET:your-super-secret-key}
      expiration: 86400000 # 24 hours
```

### JWT with RS256 (Auto-generated keys)
```yaml
universal:
  security:
    auth-type: JWT
    jwt:
      algorithm: RS256
      rsa-keys:
        auto-generate: true
```

### OAuth2 Configuration
```yaml
universal:
  security:
    auth-type: OAUTH2
    oauth2:
      providers:
        google:
          client-id: ${GOOGLE_CLIENT_ID}
          client-secret: ${GOOGLE_CLIENT_SECRET}
```

### Mixed Authentication (JWT + OAuth2)
```yaml
universal:
  security:
    auth-type: MIXED
```

## Advanced Usage

### Custom Security Rules

```java
@RestController
@RequestMapping("/api")
public class ApiController {
    
    @GetMapping("/public")
    public String publicEndpoint() {
        return "Public access";
    }
    
    @SecuredEndpoint(roles = {"ADMIN"})
    @GetMapping("/admin")
    public String adminEndpoint() {
        return "Admin only";
    }
    
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user")
    public String userEndpoint() {
        return "User access";
    }
}
```

### Accessing Security Utilities

```java
@Service
public class YourService {
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    public void yourMethod() {
        Optional<String> username = SecurityUtils.getCurrentUsername();
        boolean isAdmin = SecurityUtils.hasRole("ADMIN");
    }
}
```

## License

MIT License

## Support

For issues and questions, please visit our GitHub repository.