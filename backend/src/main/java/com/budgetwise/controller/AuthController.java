package com.budgetwise.controller;

import com.budgetwise.config.OAuth2Config;
import com.budgetwise.dto.ApiResponse;
import com.budgetwise.dto.LoginRequest;
import com.budgetwise.dto.RegisterRequest;
import com.budgetwise.dto.UserResponse;
import com.budgetwise.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final OAuth2Config oAuth2Config;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();
    private final SecurityContextHolderStrategy securityContextHolderStrategy = SecurityContextHolder.getContextHolderStrategy();

    public AuthController(AuthService authService,
                          AuthenticationManager authenticationManager,
                          OAuth2Config oAuth2Config) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.oAuth2Config = oAuth2Config;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse user = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account created successfully. You can now log in.", user));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserResponse>> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request,
            HttpServletResponse response) {

        String normalizedEmail = loginRequest.getEmail().toLowerCase(java.util.Locale.ROOT).trim();
        if (loginRequest.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new org.springframework.security.authentication.BadCredentialsException("Invalid credentials");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, loginRequest.getPassword())
        );

        // Renew any pre-authentication session ID to prevent session fixation.
        if (request.getSession(false) != null) request.changeSessionId();
        SecurityContext context = securityContextHolderStrategy.createEmptyContext();
        context.setAuthentication(authentication);
        securityContextHolderStrategy.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        UserResponse user = authService.getCurrentUser(authentication);
        return ResponseEntity.ok(ApiResponse.success("Login successful.", user));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User is not authenticated."));
        }

        UserResponse user = authService.getCurrentUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("User record could not be found."));
        }

        return ResponseEntity.ok(ApiResponse.success("Current user profile retrieved.", user));
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> getCsrfToken(CsrfToken csrfToken) {
        Map<String, String> tokenMap = new HashMap<>();
        if (csrfToken != null) {
            tokenMap.put("token", csrfToken.getToken());
            tokenMap.put("headerName", csrfToken.getHeaderName());
            tokenMap.put("parameterName", csrfToken.getParameterName());
        }
        return ResponseEntity.ok(tokenMap);
    }

    @GetMapping("/oauth2-status")
    public ResponseEntity<Map<String, Object>> getOAuth2Status() {
        boolean enabled = oAuth2Config.isGoogleOAuthEnabled();
        Map<String, Object> status = new HashMap<>();
        status.put("googleConfigured", enabled);
        status.put("loginUrl", enabled ? "/oauth2/authorization/google" : null);
        status.put("message", enabled
                ? "Google OAuth 2.0 is active and ready."
                : "Google OAuth 2.0 requires Google Cloud credentials (GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET).");
        return ResponseEntity.ok(status);
    }
}
