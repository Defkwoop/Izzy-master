package com.example.constructionsite;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import org.springframework.stereotype.Component;

import com.vaadin.flow.i18n.I18NProvider;

/**
 * Supplies all UI text (via getTranslation("some.key") calls in the
 * views) from plain .properties files instead of hardcoded strings.
 *
 * - translations.properties           -> English (default/fallback)
 * - translations_hr.properties        -> Croatian
 *
 * To add another language: create translations_XX.properties with the
 * same keys, and add its Locale to getProvidedLocales() below.
 */
@Component
public class TranslationProvider implements I18NProvider {

    public static final Locale ENGLISH = Locale.ENGLISH;
    public static final Locale CROATIAN = Locale.forLanguageTag("hr");

    private final Map<Locale, Properties> cache = new HashMap<>();

    @Override
    public List<Locale> getProvidedLocales() {
        return List.of(ENGLISH, CROATIAN);
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params) {
        Properties bundle = loadBundle(locale);
        String value = bundle.getProperty(key, "!" + key + "!");
        if (params.length > 0) {
            value = MessageFormat.format(value, params);
        }
        return value;
    }

    private Properties loadBundle(Locale locale) {
        return cache.computeIfAbsent(locale, this::readPropertiesFile);
    }

    private Properties readPropertiesFile(Locale locale) {
        String fileName = CROATIAN.getLanguage().equals(locale.getLanguage())
                ? "translations_hr.properties"
                : "translations.properties";

        Properties properties = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream != null) {
                properties.load(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            // Falls through with an empty Properties - getTranslation()
            // will show "!key!" placeholders if a file is missing,
            // making problems obvious during development.
        }
        return properties;
    }
}