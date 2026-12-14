package com.budgetwise.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;

import java.util.Collections;
import java.util.Iterator;

@Configuration
public class OAuth2Config {

    @Value("${app.oauth2.google.clientId:}")
    private String googleClientId;

    @Value("${app.oauth2.google.clientSecret:}")
    private String googleClientSecret;

    public boolean isGoogleOAuthEnabled() {
        return googleClientId != null && !googleClientId.trim().isEmpty()
                && googleClientSecret != null && !googleClientSecret.trim().isEmpty();
    }

    @Bean
    public ClientRegistrationRepository clientRegistrationRepository() {
        if (isGoogleOAuthEnabled()) {
            ClientRegistration google = CommonOAuth2Provider.GOOGLE.getBuilder("google")
                    .clientId(googleClientId.trim())
                    .clientSecret(googleClientSecret.trim())
                    .scope("openid", "profile", "email")
                    .build();
            return new InMemoryClientRegistrationRepository(google);
        }

        // Safe fallback repository when Google OAuth credentials are not provided
        return new SafeEmptyClientRegistrationRepository();
    }

    /**
     * Safe empty implementation that prevents Spring Boot startup failures
     * when OAuth2 credentials are not configured in environment.
     */
    public static class SafeEmptyClientRegistrationRepository
            implements ClientRegistrationRepository, Iterable<ClientRegistration> {

        @Override
        public ClientRegistration findByRegistrationId(String registrationId) {
            return null;
        }

        @Override
        public Iterator<ClientRegistration> iterator() {
            return Collections.emptyIterator();
        }
    }
}
