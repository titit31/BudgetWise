package com.budgetwise.config;
import com.budgetwise.entity.User;
import com.budgetwise.repository.UserRepository;
import com.budgetwise.service.BudgetWisePrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public final class SessionCredentialFilter extends OncePerRequestFilter {
    public static final String REVISION = "budgetwise.credentialRevision";
    private final UserRepository users;
    public SessionCredentialFilter(UserRepository users) { this.users = users; }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        HttpSession session = request.getSession(false);
        if (authentication != null && authentication.isAuthenticated() && session != null) {
            Object principal = authentication.getPrincipal();
            String email = null;
            String revision = null;
            if (principal instanceof BudgetWisePrincipal local) {
                email = local.getUsername(); revision = local.getCredentialRevision();
            } else if (principal instanceof OAuth2User google) {
                email = google.getAttribute("email"); revision = (String) session.getAttribute(REVISION);
            }
            if (email != null) {
                User user = users.findByEmailIgnoreCase(email).orElse(null);
                if (user == null || !user.isEnabled() || !user.getCredentialRevision().equals(revision)) {
                    session.invalidate();
                    SecurityContextHolder.clearContext();
                    // Continue anonymously: public login/recovery still works; protected routes return 401.
                }
            }
        }
        chain.doFilter(request, response);
    }
}
