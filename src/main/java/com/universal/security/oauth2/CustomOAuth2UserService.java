package com.universal.security.oauth2;

import com.universal.security.model.User;
import com.universal.security.model.Role;
import com.universal.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
    
    private final UserRepository userRepository;
    private final DefaultOAuth2UserService defaultOAuth2UserService = new DefaultOAuth2UserService();
    
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = defaultOAuth2UserService.loadUser(userRequest);
        
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oAuth2User.getAttributes();
        
        String email = extractEmail(registrationId, attributes);
        String name = oAuth2User.getName();
        
        User user = userRepository.findByEmail(email)
            .orElseGet(() -> createNewUser(email, name, registrationId));
        
        return oAuth2User;
    }
    
    private String extractEmail(String registrationId, Map<String, Object> attributes) {
        switch (registrationId) {
            case "google":
                return (String) attributes.get("email");
            case "github":
                return (String) attributes.get("email");
            case "facebook":
                return (String) attributes.get("email");
            default:
                return (String) attributes.get("email");
        }
    }
    
    private User createNewUser(String email, String name, String provider) {
        User user = User.builder()
            .email(email)
            .username(email)
            .firstName(name)
            .password("") // OAuth2 users don't have passwords
            .enabled(true)
            .accountNonExpired(true)
            .accountNonLocked(true)
            .credentialsNonExpired(true)
            .roles(Set.of(createDefaultRole()))
            .build();
        
        return userRepository.save(user);
    }
    
    private Role createDefaultRole() {
        return Role.builder()
            .name("ROLE_USER")
            .description("Default user role")
            .build();
    }
}