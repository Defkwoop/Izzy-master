package com.example.constructionsite;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class AbuseProtection {

    private final FixedWindowLimiter limits
            = new FixedWindowLimiter(2048, Clock.systemUTC());

    public boolean allowLogin(String username) {
        String normalized = username == null
                ? ""
                : username.trim().toLowerCase(Locale.ROOT);

        if (normalized.length() > 64) {
            return false;
        }

        return limits.allow(
                "login-global", 60, Duration.ofMinutes(5)
        ) && limits.allow(
                "login-user:" + hash(normalized),
                10,
                Duration.ofMinutes(15)
        );
    }

    public boolean allowContact(String sessionId) {
        return limits.allow(
                "contact-session:" + hash(sessionId),
                3,
                Duration.ofMinutes(15)
        ) && limits.allow(
                "contact-global", 30, Duration.ofHours(1)
        );
    }

    public boolean allowUpload(String sessionId) {
        return limits.allow(
                "upload-session:" + hash(sessionId),
                10,
                Duration.ofMinutes(15)
        ) && limits.allow(
                "upload-global", 100, Duration.ofHours(1)
        );
    }

    private static String hash(String value) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(value.getBytes(StandardCharsets.UTF_8))
            );
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
