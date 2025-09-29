package com.universal.security.config;

import com.universal.security.properties.UniversalSecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@RequiredArgsConstructor
public class CorsConfig {
    
    private final UniversalSecurityProperties properties;
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        if (properties.getCors().isEnabled()) {
            configuration.setAllowedOrigins(properties.getCors().getAllowedOrigins());
            configuration.setAllowedMethods(properties.getCors().getAllowedMethods());
            configuration.setAllowedHeaders(properties.getCors().getAllowedHeaders());
            configuration.setAllowCredentials(properties.getCors().isAllowCredentials());
            configuration.setMaxAge(properties.getCors().getMaxAge());
        }
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}