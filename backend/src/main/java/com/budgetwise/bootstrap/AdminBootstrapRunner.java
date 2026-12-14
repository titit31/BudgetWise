package com.budgetwise.bootstrap;

import com.budgetwise.entity.AuthProvider;
import com.budgetwise.entity.Role;
import com.budgetwise.entity.User;
import com.budgetwise.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Secure Administrator Provisioning Procedure.
 *
 * This runner checks environment variables (ADMIN_EMAIL, ADMIN_PASSWORD, ADMIN_NAME)
 * upon application startup. If provided, it provisions or synchronizes the administrator
 * account in MySQL using BCrypt password hashing, without hardcoding any credentials in code.
 */
@Component
public class AdminBootstrapRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Value("${app.admin.name:System Administrator}")
    private String adminName;

    public AdminBootstrapRunner(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.trim().isEmpty() || adminPassword == null || adminPassword.trim().isEmpty()) {
            log.info("--------------------------------------------------------------------------------");
            log.info("[Admin Provisioning] No initial admin credentials configured via environment variables.");
            log.info("[Admin Provisioning] Set ADMIN_EMAIL and ADMIN_PASSWORD in .env to securely bootstrap an admin.");
            log.info("--------------------------------------------------------------------------------");
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase();
        Optional<User> existingUser = userRepository.findByEmailIgnoreCase(normalizedEmail);

        if (existingUser.isEmpty()) {
            User admin = new User();
            admin.setFullName(adminName != null && !adminName.trim().isEmpty() ? adminName.trim() : "System Administrator");
            admin.setEmail(normalizedEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword.trim()));
            admin.setRole(Role.ROLE_ADMIN);
            admin.setAuthProvider(AuthProvider.LOCAL);
            admin.setEnabled(true);

            userRepository.save(admin);
            log.info("--------------------------------------------------------------------------------");
            log.info("[Admin Provisioning] SUCCESS: Administrator account provisioned for: {}", normalizedEmail);
            log.info("--------------------------------------------------------------------------------");
        } else {
            User admin = existingUser.get();
            boolean updated = false;

            if (admin.getRole() != Role.ROLE_ADMIN) {
                admin.setRole(Role.ROLE_ADMIN);
                updated = true;
            }

            // Sync password if updated via secure environment injection
            admin.setPassword(passwordEncoder.encode(adminPassword.trim()));
            updated = true;

            if (updated) {
                userRepository.save(admin);
                log.info("[Admin Provisioning] Administrator credentials/roles synchronized for: {}", normalizedEmail);
            }
        }
    }
}
