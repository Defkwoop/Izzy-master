package com.example.constructionsite;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/** Creates the initial administrator and permanently closes public setup. */
@Service
public class AdminRegistrationService {

    private final AdminUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AdminRegistrationService(
            AdminUserRepository repository,
            PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean isRegistrationOpen() {
        return repository.count() == 0;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void registerFirstAdmin(String username, String password) {
        if (repository.count() != 0) {
            throw new IllegalStateException(
                    "An administrator has already been registered."
            );
        }

        String normalizedUsername = username == null
                ? ""
                : username.trim().toLowerCase(Locale.ROOT);

        if (!normalizedUsername.matches("[a-z0-9._-]{3,64}")) {
            throw new IllegalArgumentException(
                    "Username must be 3-64 characters and use only letters, "
                            + "numbers, dots, dashes or underscores."
            );
        }

        if (password == null || password.length() < 12) {
            throw new IllegalArgumentException(
                    "Password must contain at least 12 characters."
            );
        }

        repository.saveAndFlush(
                new AdminUser(
                        normalizedUsername,
                        passwordEncoder.encode(password)
                )
        );
    }
}