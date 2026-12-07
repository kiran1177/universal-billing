
package com.billing.universal_billing;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserAccount createStaff(String username, String password) {

        if (username == null || username.isBlank()
                || username.trim().length() > 50) {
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

        UserAccount staff = new UserAccount(
            cleanUsername,
            passwordEncoder.encode(password),
            UserAccount.Role.STAFF
        );

        return userAccountRepository.save(staff);
    }
}
