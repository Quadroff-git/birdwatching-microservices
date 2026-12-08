package org.pileka.bird_service.test_util;

import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdDTO;
import org.pileka.bird_service.model.Bird;
import org.pileka.bird_service.model.BirdTranslation;
import org.pileka.bird_service.model.ConservationStatus;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public final class BirdTestUtil {

    public static final String ENGLISH = "en";
    public static final String RUSSIAN = "ru";

    public static Bird getBird() {
        Bird peregrineFalcon = Bird.builder()
                .id(1L)
                .scientificName("Falco peregrinus")
                .family("Falconidae")
                .conservationStatus(ConservationStatus.LEAST_CONCERN)
                .imageUrl("https://example.com/images/peregrine-falcon.jpg")
                .averageWingspan(100.0)
                .averageWeight(950.0)
                .build();

        LocalDateTime now = LocalDateTime.now();
        peregrineFalcon.setCreatedAt(now);
        peregrineFalcon.setUpdatedAt(now);
        peregrineFalcon.addTranslation(getEnglishTranslation());

        return peregrineFalcon;
    }

    public static BirdTranslation getEnglishTranslation() {
        BirdTranslation translation = new BirdTranslation();
        translation.setLanguageCode(ENGLISH);
        translation.setCommonName("Peregrine Falcon");
        translation.setTypicalHabitat("Wide variety of habitats from mountains to cities");
        translation.setDescription(
                "The peregrine falcon is known for its incredible speed, reaching over 320 km/h during hunting dives."
        );
        translation.setDiet("Medium-sized birds like pigeons and doves");
        return translation;
    }

    public static BirdTranslation getRussianTranslation() {
        BirdTranslation translation = new BirdTranslation();
        translation.setLanguageCode(RUSSIAN);
        translation.setCommonName("Сапсан");
        translation.setTypicalHabitat("Разнообразные места обитания: от гор до городов");
        translation.setDescription("Сапсан известен своей огромной скоростью в пикирующем полёте.");
        translation.setDiet("Птицы среднего размера, например голуби");
        return translation;
    }

    public static CreateUpdateBirdDTO getCreateUpdateBirdDto() {
        CreateUpdateBirdDTO peregrineFalcon = new CreateUpdateBirdDTO();
        peregrineFalcon.setCommonName("Peregrine Falcon");
        peregrineFalcon.setScientificName("Falco peregrinus");
        peregrineFalcon.setFamily("Falconidae");
        peregrineFalcon.setConservationStatus(ConservationStatus.LEAST_CONCERN);
        peregrineFalcon.setTypicalHabitat("Wide variety of habitats from mountains to cities");
        peregrineFalcon.setDescription(
                "The peregrine falcon is known for its incredible speed, reaching over 320 km/h during hunting dives."
        );
        peregrineFalcon.setImageUrl("https://example.com/images/peregrine-falcon.jpg");
        peregrineFalcon.setAverageWingspan(100.0);
        peregrineFalcon.setAverageWeight(950.0);
        peregrineFalcon.setDiet("Medium-sized birds like pigeons and doves");

        return peregrineFalcon;
    }

    public static void assertDtoEqualsModel(ResponseBirdDTO dto, Bird bird, BirdTranslation translation) {
        assertEquals(bird.getId(), dto.getId());
        assertEquals(bird.getScientificName(), dto.getScientificName());
        assertEquals(bird.getFamily(), dto.getFamily());
        assertEquals(bird.getConservationStatus(), dto.getConservationStatus());
        assertEquals(bird.getImageUrl(), dto.getImageUrl());
        assertEquals(bird.getAverageWingspan(), dto.getAverageWingspan());
        assertEquals(bird.getAverageWeight(), dto.getAverageWeight());
        if (translation == null) {
            assertNull(dto.getCommonName());
            assertNull(dto.getTypicalHabitat());
            assertNull(dto.getDescription());
            assertNull(dto.getDiet());
        } else {
            assertEquals(translation.getCommonName(), dto.getCommonName());
            assertEquals(translation.getTypicalHabitat(), dto.getTypicalHabitat());
            assertEquals(translation.getDescription(), dto.getDescription());
            assertEquals(translation.getDiet(), dto.getDiet());
        }
        assertEquals(bird.getCreatedAt().getHour(), dto.getCreatedAt().getHour());
        assertEquals(bird.getUpdatedAt().getMinute(), dto.getUpdatedAt().getMinute());
        assertEquals(bird.getUpdatedAt().getSecond(), dto.getUpdatedAt().getSecond());
    }

    public static void assertDtoEqualsModel(ResponseBirdDTO dto, Bird bird, String language) {
        assertDtoEqualsModel(dto, bird, bird.findTranslation(language).orElse(null));
    }

    public static void assertModelEqualsDto(Bird bird, CreateUpdateBirdDTO dto) {
        assertEquals(dto.getScientificName(), bird.getScientificName());
        assertEquals(dto.getFamily(), bird.getFamily());
        assertEquals(dto.getConservationStatus(), bird.getConservationStatus());
        assertEquals(dto.getImageUrl(), bird.getImageUrl());
        assertEquals(dto.getAverageWingspan(), bird.getAverageWingspan());
        assertEquals(dto.getAverageWeight(), bird.getAverageWeight());
    }

    public static void assertTranslationEqualsDto(BirdTranslation translation, CreateUpdateBirdDTO dto) {
        assertEquals(dto.getCommonName(), translation.getCommonName());
        assertEquals(dto.getTypicalHabitat(), translation.getTypicalHabitat());
        assertEquals(dto.getDescription(), translation.getDescription());
        assertEquals(dto.getDiet(), translation.getDiet());
    }

}
