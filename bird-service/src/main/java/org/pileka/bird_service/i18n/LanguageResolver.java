package org.pileka.bird_service.i18n;

import org.pileka.bird_service.model.Bird;
import org.pileka.bird_service.model.BirdTranslation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.Locale;

@Component
public class LanguageResolver {

    private static final String FALLBACK_LANGUAGE = "en";
    private static final String LANGUAGE_PATTERN = "^[a-z]{2,3}$";

    private final String defaultLanguage;

    public LanguageResolver(@Value("${app.i18n.default-language:en}") String defaultLanguage) {
        String normalized = normalize(defaultLanguage);
        this.defaultLanguage = normalized != null ? normalized : FALLBACK_LANGUAGE;
    }

    public String defaultLanguage() {
        return defaultLanguage;
    }

    /**
     * Normalizes a language tag to its lowercase primary ISO 639 subtag.
     *
     * @return the normalized language or {@code null} when the tag is blank or invalid
     */
    public String normalize(String tag) {
        if (tag == null || tag.isBlank()) {
            return null;
        }
        String language;
        try {
            language = Locale.forLanguageTag(tag.trim()).getLanguage();
        } catch (IllegalArgumentException e) {
            return null;
        }
        language = language.toLowerCase(Locale.ROOT);
        return language.matches(LANGUAGE_PATTERN) ? language : null;
    }

    public String resolve(Locale locale) {
        if (locale == null) {
            return defaultLanguage;
        }
        String language = normalize(locale.getLanguage());
        return language != null ? language : defaultLanguage;
    }

    public String resolveWrite(String contentLanguage) {
        if (contentLanguage == null || contentLanguage.isBlank()) {
            return defaultLanguage;
        }
        return normalize(contentLanguage);
    }

    public BirdTranslation select(Bird bird, String language) {
        if (bird == null || bird.getTranslations() == null || bird.getTranslations().isEmpty()) {
            return null;
        }
        String wanted = language != null ? language : defaultLanguage;
        return bird.findTranslation(wanted)
                .or(() -> bird.findTranslation(defaultLanguage))
                .orElseGet(() -> bird.getTranslations().stream()
                        .min(Comparator.comparing(BirdTranslation::getLanguageCode))
                        .orElse(null));
    }
}
