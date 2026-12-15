package com.budgetwise.service;

import com.budgetwise.dto.*;
import com.budgetwise.entity.User;
import com.budgetwise.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class AccountManagementService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserRepository users;
    private final AuthService auth;
    private final PasswordEncoder encoder;

    public AccountManagementService(UserRepository users, AuthService auth, PasswordEncoder encoder) {
        this.users = users;
        this.auth = auth;
        this.encoder = encoder;
    }

    private User currentLocked(Authentication authentication) {
        String email = auth.extractEmailFromAuth(authentication);
        if (email == null) throw new AccessDeniedException("Sign in first.");
        User user = users.lockByEmail(email).orElseThrow(() -> new AccessDeniedException("Account unavailable."));
        if (!user.isEnabled()) throw new AccessDeniedException("Account unavailable.");
        return user;
    }

    @Transactional
    public UserResponse updateProfile(Authentication authentication, ProfileUpdateRequest request) {
        User user = currentLocked(authentication);
        String name = request.fullName().strip();
        if (name.length() < 2 || name.length() > 100 || name.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Full name must contain 2 to 100 printable characters.");
        }
        // Email, role, provider and ID are deliberately not editable via this request.
        user.setFullName(name);
        return UserResponse.fromEntity(users.save(user));
    }

    public record RecoveryMessage(String email, String token) {}

    @Transactional
    public RecoveryMessage issueReset(String email) {
        User user = users.lockByEmail(email.strip().toLowerCase(Locale.ROOT)).orElse(null);
        if (user == null || !user.isEnabled() || !hasPassword(user)) return null;
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (user.getResetRequestedAt() != null && user.getResetRequestedAt().plusMinutes(1).isAfter(now)) return null;
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        user.setResetTokenHash(hash(raw));
        user.setResetTokenExpiresAt(now.plusMinutes(15));
        user.setResetRequestedAt(now);
        return new RecoveryMessage(user.getEmail(), raw);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        validatePassword(request.newPassword(), request.confirmPassword());
        String digest = hash(request.token());
        User user = users.lockByResetTokenHash(digest).orElseThrow(AccountManagementService::invalidToken);
        if (!user.isEnabled() || !hasPassword(user) || !digest.equals(user.getResetTokenHash())
                || user.getResetTokenExpiresAt() == null
                || !user.getResetTokenExpiresAt().isAfter(LocalDateTime.now(ZoneOffset.UTC))) throw invalidToken();
        applyPassword(user, request.newPassword());
    }

    @Transactional
    public void changePassword(Authentication authentication, ChangePasswordRequest request) {
        validatePassword(request.newPassword(), request.confirmPassword());
        User user = currentLocked(authentication);
        if (!hasPassword(user)) throw new IllegalArgumentException("This Google-only account uses Google to manage its password.");
        if (request.currentPassword().getBytes(StandardCharsets.UTF_8).length > 72
                || !encoder.matches(request.currentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        applyPassword(user, request.newPassword());
    }

    private void applyPassword(User user, String newPassword) {
        if (encoder.matches(newPassword, user.getPassword())) throw new IllegalArgumentException("Choose a different password.");
        user.setPassword(encoder.encode(newPassword));
        user.clearResetToken();
        user.rotateCredentialRevision();
    }

    public static boolean hasPassword(User user) {
        return user.getPassword() != null && !user.getPassword().isBlank();
    }

    public static void validatePassword(String password, String confirmation) {
        if (password == null || password.length() < 8 || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must contain at least 8 characters and at most 72 UTF-8 bytes.");
        }
        if (!password.equals(confirmation)) throw new IllegalArgumentException("Passwords do not match.");
    }

    private static IllegalArgumentException invalidToken() {
        return new IllegalArgumentException("This reset link is invalid, expired, or already used. Request a new one.");
    }

    private static String hash(String raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException("SHA-256 unavailable", e); }
    }
}
