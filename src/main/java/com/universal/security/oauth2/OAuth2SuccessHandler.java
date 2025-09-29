package com.universal.security.oauth2;

import com.universal.security.jwt.JwtTokenProvider;
import com.universal.security.properties.UniversalSecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    
    private final JwtTokenProvider tokenProvider;
    private final UniversalSecurityProperties properties;
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException {
        String token = tokenProvider.generateToken(authentication);
        String targetUrl = properties.getOauth2().getDefaultSuccessUrl() + "?token=" + token;
        
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}