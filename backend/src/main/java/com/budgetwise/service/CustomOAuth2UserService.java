package com.budgetwise.service;

import com.budgetwise.entity.*;
import com.budgetwise.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
    private final UserRepository users;
    public CustomOAuth2UserService(UserRepository users) { this.users = users; }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User profile = super.loadUser(request);
        User user = resolve(profile);
        return new DefaultOAuth2User(List.of(new SimpleGrantedAuthority(user.getRole().name())), profile.getAttributes(), "email");
    }

    @Transactional
    public OidcUser loadOidcUser(OidcUserRequest request) {
        OidcUser profile = new OidcUserService().loadUser(request);
        User user = resolve(profile);
        var roles = List.of(new SimpleGrantedAuthority(user.getRole().name()));
        return profile.getUserInfo() == null
                ? new DefaultOidcUser(roles, profile.getIdToken(), "email")
                : new DefaultOidcUser(roles, profile.getIdToken(), profile.getUserInfo(), "email");
    }

    private User resolve(OAuth2User profile) {
        String email = profile.getAttribute("email");
        String subject = profile.getAttribute("sub");
        String name = profile.getAttribute("name");
        if (email == null || email.isBlank() || subject == null || subject.isBlank()
                || !Boolean.TRUE.equals(profile.getAttribute("email_verified"))) {
            throw new OAuth2AuthenticationException("Verified Google identity required");
        }
        email = email.strip().toLowerCase(Locale.ROOT);
        User user = users.findByEmailIgnoreCase(email).orElse(null);
        if (user == null) {
            String fullName = name == null || name.isBlank() ? "Google User" : name.strip();
            if (fullName.length() > 100) fullName = fullName.substring(0, 100);
            user = new User(fullName, email, null, Role.ROLE_STUDENT, AuthProvider.GOOGLE);
            user.setProviderId(subject);
            return users.save(user);
        }
        if (!user.isEnabled() || (user.getProviderId() != null && !subject.equals(user.getProviderId()))) {
            throw new OAuth2AuthenticationException("Google identity does not match this account");
        }
        if (user.getProviderId() == null) {
            // Never implicitly link Google to a privileged local account.
            if (user.getRole() == Role.ROLE_ADMIN) throw new OAuth2AuthenticationException("Use administrator email/password sign-in");
            // Google is authoritative for Gmail and Workspace addresses only.
            String hostedDomain = profile.getAttribute("hd");
            if (!email.endsWith("@gmail.com") && (hostedDomain == null || !email.endsWith("@" + hostedDomain.toLowerCase(Locale.ROOT)))) {
                throw new OAuth2AuthenticationException("Use the original local sign-in method for this account");
            }
            user.setProviderId(subject);
            users.save(user);
        }
        return user;
    }
}
