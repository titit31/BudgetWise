package com.budgetwise.config;

import jakarta.servlet.ServletException;
import com.budgetwise.repository.UserRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository users;
    public OAuth2AuthenticationSuccessHandler(UserRepository users) { this.users = users; }

    @Value("${app.client.origin:http://localhost:5173}")
    private String clientOrigin;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        if (response.isCommitted()) {
            return;
        }

        if (authentication.getPrincipal() instanceof OAuth2User profile) {
            String email = profile.getAttribute("email");
            var user = email == null ? null : users.findByEmailIgnoreCase(email).orElse(null);
            if (user == null || !user.isEnabled()) {
                if (request.getSession(false) != null) request.getSession(false).invalidate();
                getRedirectStrategy().sendRedirect(request, response, clientOrigin + "/login?oauthError=1");
                return;
            }
            request.getSession(true).setAttribute(SessionCredentialFilter.REVISION, user.getCredentialRevision());
        }
        // Redirect user to the React frontend OAuth callback route
        String targetUrl = clientOrigin + "/oauth2/redirect";
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
