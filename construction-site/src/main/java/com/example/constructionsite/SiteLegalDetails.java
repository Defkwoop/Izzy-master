package com.example.constructionsite;

import java.util.List;
import java.util.Locale;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class SiteLegalDetails {

    private final Environment environment;

    public SiteLegalDetails(Environment environment) {
        this.environment = environment;

        if (environment.getProperty(
                "site.legal.require-complete",
                Boolean.class,
                false
        )) {
            List<String> required = List.of(
                    "site.legal.oib",
                    "site.legal.registry",
                    "site.legal.capital",
                    "site.legal.management",
                    "site.legal.bank",
                    "site.privacy.retention-hr",
                    "site.privacy.retention-en",
                    "site.privacy.recipients-hr",
                    "site.privacy.recipients-en",
                    "site.privacy.transfers-hr",
                    "site.privacy.transfers-en",
                    "site.privacy.log-retention-hr",
                    "site.privacy.log-retention-en"
            );

            List<String> missing = required.stream()
                    .filter(key -> value(key).isBlank())
                    .toList();

            if (!missing.isEmpty()) {
                throw new IllegalStateException(
                        "Complete the legal settings before production: "
                        + String.join(", ", missing)
                );
            }
        }
    }

    public String value(String key) {
        return environment.getProperty(key, "").trim();
    }

    public String localized(String key, Locale locale) {
        return value(
                key + ("hr".equals(locale.getLanguage())
                ? "-hr"
                : "-en")
        );
    }
}
