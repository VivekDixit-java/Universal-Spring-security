package com.universal.security.config;

import com.universal.security.jwt.JwtAuthenticationFilter;
import com.universal.security.jwt.JwtAuthenticationEntryPoint;
import com.universal.security.oauth2.OAuth2SuccessHandler;
import com.universal.security.oauth2.OAuth2FailureHandler;
import com.universal.security.properties.UniversalSecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final UniversalSecurityProperties properties;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final OAuth2SuccessHandler oAuth2SuccessHandler;
    private final OAuth2FailureHandler oAuth2FailureHandler;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Basic configuration
        http.cors(cors -> cors.configurationSource(request -> {
                var corsConfig = new org.springframework.web.cors.CorsConfiguration();
                corsConfig.setAllowedOriginPatterns(java.util.List.of("*"));
                corsConfig.setAllowedMethods(java.util.List.of("*"));
                corsConfig.setAllowedHeaders(java.util.List.of("*"));
                corsConfig.setAllowCredentials(true);
                return corsConfig;
            }))
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        
        // Configure authentication based on type
        switch (properties.getAuthType()) {
            case JWT:
                configureJwtAuth(http);
                break;
            case OAUTH2:
                configureOAuth2(http);
                break;
            case MIXED:
                configureJwtAuth(http);
                configureOAuth2(http);
                break;
            case BASIC:
                configureBasicAuth(http);
                break;
        }
        
        // Configure URL permissions
        http.authorizeHttpRequests(authorize -> authorize
            .requestMatchers(properties.getPublicUrls().toArray(String[]::new)).permitAll()
            .requestMatchers(properties.getSecuredUrls().toArray(String[]::new)).authenticated()
            .anyRequest().authenticated());
        
        // Add JWT filter
        if (properties.getAuthType() == UniversalSecurityProperties.AuthType.JWT || 
            properties.getAuthType() == UniversalSecurityProperties.AuthType.MIXED) {
            http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        }
        
        return http.build();
    }
    
    private void configureJwtAuth(HttpSecurity http) throws Exception {
        // JWT specific configuration
    }
    
    private void configureOAuth2(HttpSecurity http) throws Exception {
        http.oauth2Login(oauth2 -> oauth2
            .successHandler(oAuth2SuccessHandler)
            .failureHandler(oAuth2FailureHandler));
    }
    
    private void configureBasicAuth(HttpSecurity http) throws Exception {
        http.httpBasic(basic -> {});
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}