
package com.billing.universal_billing;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OwnerSetupService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.owner-setup-key:}")
    private String configuredSetupKey;

    public OwnerSetupService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserAccount createFirstOwner(
            String setupKey,
            String username,
            String password) {

        if (configuredSetupKey == null
                || configuredSetupKey.isBlank()) {
            throw new IllegalStateException(
                "Owner setup is not configured"
            );
        }

        if (setupKey == null || setupKey.isBlank()
                || !MessageDigest.isEqual(
                    configuredSetupKey.getBytes(StandardCharsets.UTF_8),
                    setupKey.getBytes(StandardCharsets.UTF_8))) {

            throw new SecurityException("Invalid setup key");
        }

        if (userAccountRepository.findAll().stream()
                .anyMatch(account ->
                    account.getRole() == UserAccount.Role.OWNER)) {
            throw new IllegalStateException(
                "An owner account already exists"
            );
        }

        if (username == null || username.isBlank()
                || username.length() > 50) {
            throw new IllegalArgumentException(
                "Username must contain 1 to 50 characters"
            );
        }

        if (password == null || password.length() < 12
                || password.length() > 72) {
            throw new IllegalArgumentException(
                "Password must contain 12 to 72 characters"
            );
        }

        String cleanUsername = username.trim();

        if (userAccountRepository.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException(
                "Username already exists"
            );
        }

        UserAccount owner = new UserAccount(
            cleanUsername,
            passwordEncoder.encode(password),
            UserAccount.Role.OWNER
        );

        return userAccountRepository.save(owner);
    }
}
