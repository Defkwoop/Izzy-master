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

@Component
public class TranslationProvider implements I18NProvider {

    public static final Locale ENGLISH = Locale.ENGLISH;
    public static final Locale CROATIAN = Locale.forLanguageTag("hr");

    private final Map<String, String> english
            = readBundle("translations.properties");

    private final Map<String, String> croatian
            = readBundle("translations_hr.properties");

    @Override
    public List<Locale> getProvidedLocales() {
        return List.of(ENGLISH, CROATIAN);
    }

    @Override
    public String getTranslation(
            String key,
            Locale locale,
            Object... params
    ) {
        boolean hr = locale != null
                && CROATIAN.getLanguage().equals(
                        locale.getLanguage());

        Map<String, String> bundle = hr ? croatian : english;

        String value = bundle.getOrDefault(
                key,
                english.getOrDefault(key, "!" + key + "!"));

        if (params == null || params.length == 0) {
            return value;
        }

        return new MessageFormat(
                value, hr ? CROATIAN : ENGLISH
        ).format(params);
    }

    private static Map<String, String> readBundle(
            String filename
    ) {
        Properties properties = new Properties();

        try (InputStream input = TranslationProvider.class
                .getClassLoader()
                .getResourceAsStream(filename)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Missing translation file: " + filename);
            }

            properties.load(new InputStreamReader(
                    input, StandardCharsets.UTF_8));

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Cannot read translation file: " + filename,
                    exception);
        }

        Map<String, String> values = new HashMap<>();

        for (String key : properties.stringPropertyNames()) {
            values.put(key, properties.getProperty(key));
        }

        return Map.copyOf(values);
    }
}
