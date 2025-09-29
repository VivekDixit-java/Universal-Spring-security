package com.universal.security.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import lombok.experimental.UtilityClass;
import java.util.Optional;

@UtilityClass
public class SecurityUtils {
    
    public static Optional<String> getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails) {
            return Optional.of(((UserDetails) principal).getUsername());
        } else if (principal instanceof String) {
            return Optional.of((String) principal);
        }
        
        return Optional.empty();
    }
    
    public static Optional<Authentication> getCurrentAuthentication() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication());
    }
    
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }
    
    public static boolean hasRole(String role) {
        return getCurrentAuthentication()
            .map(auth -> auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role)))
            .orElse(false);
    }
    
    public static boolean hasAuthority(String authority) {
        return getCurrentAuthentication()
            .map(auth -> auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(authority)))
            .orElse(false);
    }
    
    public static void clearContext() {
        SecurityContextHolder.clearContext();
    }
}