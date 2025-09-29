package com.universal.security;

import com.universal.security.properties.UniversalSecurityProperties;
import com.universal.security.config.SecurityConfig;
import com.universal.security.config.JwtConfig;
import com.universal.security.config.OAuth2Config;
import com.universal.security.config.CorsConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ConditionalOnProperty(
    prefix = "universal.security",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true
)
@EnableConfigurationProperties(UniversalSecurityProperties.class)
@ComponentScan(basePackages = "com.universal.security")
@Import({
    SecurityConfig.class,
    JwtConfig.class,
    OAuth2Config.class,
    CorsConfig.class
})
public class UniversalSecurityAutoConfiguration {
}