package com.budgetwise.service;

import com.budgetwise.dto.RegisterRequest;
import com.budgetwise.dto.UserResponse;
import com.budgetwise.entity.AuthProvider;
import com.budgetwise.entity.Role;
import com.budgetwise.entity.User;
import com.budgetwise.exception.DuplicateEmailException;
import com.budgetwise.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        AccountManagementService.validatePassword(request.getPassword(), request.getConfirmPassword());

        String normalizedEmail = request.getEmail().toLowerCase(java.util.Locale.ROOT).trim();
        String name = request.getFullName().strip();
        if (name.length() < 2 || name.length() > 100 || name.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Full name must contain 2 to 100 printable characters.");
        }

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("An account with this email already exists.");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User(
                name,
                normalizedEmail,
                encodedPassword,
                Role.ROLE_STUDENT,
                AuthProvider.LOCAL
        );

        User savedUser = userRepository.save(user);
        return UserResponse.fromEntity(savedUser);
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        String email = extractEmailFromAuth(authentication);
        if (email == null) {
            return null;
        }

        Optional<User> user = userRepository.findByEmailIgnoreCase(email);
        return user.map(UserResponse::fromEntity).orElse(null);
    }

    public String extractEmailFromAuth(Authentication authentication) {
        if (authentication == null) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        } else if (principal instanceof OAuth2User oAuth2User) {
            String email = (String) oAuth2User.getAttributes().get("email");
            if (email != null) {
                return email;
            }
            return oAuth2User.getName();
        } else if (principal instanceof String principalString) {
            return principalString;
        }
        return null;
    }
}
