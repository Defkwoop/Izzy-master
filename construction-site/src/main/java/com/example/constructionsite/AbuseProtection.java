package com.example.constructionsite;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

import com.vaadin.flow.server.VaadinRequest;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class AbuseProtection {

    private final FixedWindowLimiter limits =
            new FixedWindowLimiter(2048, Clock.systemUTC());

    private final String proxySecret;

    public AbuseProtection(
            @Value("${site.proxy-secret:}") String proxySecret,
            Environment environment) {

        this.proxySecret = proxySecret.trim();

        if (!this.proxySecret.isBlank()
                && this.proxySecret.length() < 32) {
            throw new IllegalArgumentException(
                    "The proxy secret must contain at least 32 characters.");
        }

        if (environment.acceptsProfiles(Profiles.of("railway"))
                && this.proxySecret.isBlank()) {
            throw new IllegalStateException(
                    "Set SITE_PROXY_SECRET before starting the railway profile.");
        }
    }

    public boolean allowLogin(
            String username, HttpServletRequest request) {

        String normalized = username == null
                ? ""
                : username.trim().toLowerCase(Locale.ROOT);

        if (normalized.length() > 64) {
            return false;
        }

        String client = clientKey(
                request.getHeader("X-Izzy-Proxy-Token"),
                request.getHeader("CF-Connecting-IP"),
                request.getRemoteAddr()
        );

        return limits.allow(
                "login-ip:" + client,
                10,
                Duration.ofMinutes(15)
        ) && limits.allow(
                "login-user:" + hash(normalized),
                10,
                Duration.ofMinutes(15)
        ) && limits.allow(
                "login-global",
                60,
                Duration.ofMinutes(5)
        );
    }

    public boolean allowContact(String sessionId) {
        return limits.allow(
                "contact-ip:" + currentClientKey(),
                6,
                Duration.ofHours(1)
        ) && limits.allow(
                "contact-session:" + hash(sessionId),
                3,
                Duration.ofMinutes(15)
        ) && limits.allow(
                "contact-global",
                30,
                Duration.ofHours(1)
        );
    }

    public boolean allowUpload(String sessionId) {
        return limits.allow(
                "upload-ip:" + currentClientKey(),
                20,
                Duration.ofMinutes(15)
        ) && limits.allow(
                "upload-session:" + hash(sessionId),
                10,
                Duration.ofMinutes(15)
        ) && limits.allow(
                "upload-global",
                100,
                Duration.ofHours(1)
        );
    }

    private String currentClientKey() {
        VaadinRequest request = VaadinRequest.getCurrent();

        if (request == null) {
            return hash("no-current-http-request");
        }

        return clientKey(
                request.getHeader("X-Izzy-Proxy-Token"),
                request.getHeader("CF-Connecting-IP"),
                request.getRemoteAddr()
        );
    }

    private String clientKey(
            String suppliedToken,
            String cloudflareIp,
            String remoteIp) {

        String address = null;

        boolean trustedProxy = !proxySecret.isBlank()
                && suppliedToken != null
                && MessageDigest.isEqual(
                        proxySecret.getBytes(StandardCharsets.UTF_8),
                        suppliedToken.getBytes(StandardCharsets.UTF_8)
                );

        if (trustedProxy) {
            address = normalizedIp(cloudflareIp);
        }

        if (address == null) {
            address = normalizedIp(remoteIp);
        }

        return hash(
                address == null ? "unknown-client" : address);
    }

    private static String normalizedIp(String value) {
        if (value == null) {
            return null;
        }

        String address = value.trim();

        if (address.length() > 45
                || !address.matches("[0-9a-fA-F:.]+")) {
            return null;
        }

        if (!address.contains(":")) {
            String[] octets = address.split("\\.", -1);

            if (octets.length != 4) {
                return null;
            }

            for (String octet : octets) {
                if (!octet.matches("[0-9]{1,3}")
                        || Integer.parseInt(octet) > 255) {
                    return null;
                }
            }
        }

        try {
            // Only numeric IP literals reach this call.
            return InetAddress.getByName(address)
                    .getHostAddress();
        } catch (UnknownHostException exception) {
            return null;
        }
    }

    private static String hash(String value) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(value.getBytes(
                                    StandardCharsets.UTF_8))
            );
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}