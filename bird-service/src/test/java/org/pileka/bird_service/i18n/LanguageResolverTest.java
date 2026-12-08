package org.pileka.bird_service.i18n;

import org.junit.jupiter.api.Test;
import org.pileka.bird_service.model.Bird;
import org.pileka.bird_service.model.BirdTranslation;
import org.pileka.bird_service.test_util.BirdTestUtil;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LanguageResolverTest {

    private final LanguageResolver resolver = new LanguageResolver("en");

    @Test
    void normalizeReturnsPrimaryLowerCaseSubtag() {
        assertEquals("en", resolver.normalize("EN"));
        assertEquals("en", resolver.normalize("en-US"));
        assertEquals("ru", resolver.normalize("ru-RU"));
        assertEquals("be", resolver.normalize("be"));
    }

    @Test
    void normalizeRejectsInvalidTags() {
        assertNull(resolver.normalize(null));
        assertNull(resolver.normalize(""));
        assertNull(resolver.normalize("   "));
        assertNull(resolver.normalize("und"));
        assertNull(resolver.normalize("english"));
        assertNull(resolver.normalize("x"));
        assertNull(resolver.normalize("!!"));
    }

    @Test
    void resolveUsesLocaleLanguageAndFallsBackToDefault() {
        assertEquals("en", resolver.resolve(null));
        assertEquals("en", resolver.resolve(Locale.ROOT));
        assertEquals("ru", resolver.resolve(Locale.forLanguageTag("ru-RU")));
        assertEquals("en", resolver.resolve(Locale.forLanguageTag("en-US")));
    }

    @Test
    void resolveWriteUsesHeaderThenDefault() {
        assertEquals("en", resolver.resolveWrite(null));
        assertEquals("en", resolver.resolveWrite("   "));
        assertEquals("ru", resolver.resolveWrite("ru-RU"));
        assertEquals("de", resolver.resolveWrite("DE"));
        assertNull(resolver.resolveWrite("english"));
    }

    @Test
    void invalidConfiguredDefaultFallsBackToEnglish() {
        LanguageResolver invalidDefault = new LanguageResolver("english");
        assertEquals("en", invalidDefault.defaultLanguage());
    }

    @Test
    void selectPrefersExactThenDefaultThenFirstAvailable() {
        Bird bird = BirdTestUtil.getBird();
        bird.addTranslation(BirdTestUtil.getRussianTranslation());

        assertEquals(BirdTestUtil.ENGLISH,
                resolver.select(bird, BirdTestUtil.ENGLISH).getLanguageCode());
        assertEquals(BirdTestUtil.RUSSIAN,
                resolver.select(bird, BirdTestUtil.RUSSIAN).getLanguageCode());
        assertEquals(BirdTestUtil.ENGLISH,
                resolver.select(bird, "de").getLanguageCode());
    }

    @Test
    void selectFallsBackToFirstTranslationWhenDefaultIsMissing() {
        Bird bird = Bird.builder()
                .scientificName("Falco peregrinus")
                .build();
        BirdTranslation russian = BirdTestUtil.getRussianTranslation();
        bird.addTranslation(russian);

        assertEquals(BirdTestUtil.RUSSIAN, resolver.select(bird, BirdTestUtil.ENGLISH).getLanguageCode());
    }

    @Test
    void selectReturnsNullWhenBirdHasNoTranslations() {
        Bird bird = Bird.builder().scientificName("Falco peregrinus").build();

        assertNull(resolver.select(bird, BirdTestUtil.ENGLISH));
        assertNull(resolver.select(null, BirdTestUtil.ENGLISH));
    }
}
