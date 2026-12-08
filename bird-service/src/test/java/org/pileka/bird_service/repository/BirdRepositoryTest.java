package org.pileka.bird_service.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.pileka.bird_service.dto.QueryBirdDTO;
import org.pileka.bird_service.model.Bird;
import org.pileka.bird_service.model.BirdTranslation;
import org.pileka.bird_service.model.ConservationStatus;
import org.pileka.bird_service.specification.BirdSpecificationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class BirdRepositoryTest {

    private static final String ENGLISH = "en";
    private static final String RUSSIAN = "ru";

    @Autowired
    BirdRepository birdRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    void localizedCommonNameFilterMatchesRequestedLanguageOnly() {
        saveBirds();

        QueryBirdDTO englishQuery = new QueryBirdDTO();
        englishQuery.setCommonName("FALCON");
        List<Bird> english = birdRepository.findAll(
                BirdSpecificationUtil.buildFromQueryDTO(englishQuery, ENGLISH));

        assertEquals(1, english.size());
        assertEquals("Falco peregrinus", english.get(0).getScientificName());

        QueryBirdDTO russianQuery = new QueryBirdDTO();
        russianQuery.setCommonName("дербник");
        List<Bird> russian = birdRepository.findAll(
                BirdSpecificationUtil.buildFromQueryDTO(russianQuery, RUSSIAN));

        assertEquals(1, russian.size());
        assertEquals("Falco columbarius", russian.get(0).getScientificName());
    }

    @Test
    void localizedFiltersMatchOnlyWhenTranslationExists() {
        saveBirds();

        QueryBirdDTO query = new QueryBirdDTO();
        query.setCommonName("falcon");

        List<Bird> result = birdRepository.findAll(
                BirdSpecificationUtil.buildFromQueryDTO(query, "de"));

        assertTrue(result.isEmpty());
    }

    @Test
    void localizedHabitatAndDietFiltersUseSameTranslation() {
        saveBirds();

        QueryBirdDTO habitatQuery = new QueryBirdDTO();
        habitatQuery.setTypicalHabitat("cities");
        habitatQuery.setDiet("pigeons");
        List<Bird> english = birdRepository.findAll(
                BirdSpecificationUtil.buildFromQueryDTO(habitatQuery, ENGLISH));

        assertEquals(1, english.size());
        assertEquals("Falco peregrinus", english.get(0).getScientificName());

        QueryBirdDTO russianQuery = new QueryBirdDTO();
        russianQuery.setTypicalHabitat("города");
        russianQuery.setDiet("голуби");
        List<Bird> russian = birdRepository.findAll(
                BirdSpecificationUtil.buildFromQueryDTO(russianQuery, RUSSIAN));

        assertEquals(1, russian.size());
        assertEquals("Falco peregrinus", russian.get(0).getScientificName());
    }

    @Test
    void localizedFiltersDoNotCrossLanguageRows() {
        saveBirds();

        QueryBirdDTO query = new QueryBirdDTO();
        query.setCommonName("falcon");
        query.setTypicalHabitat("города");

        List<Bird> result = birdRepository.findAll(
                BirdSpecificationUtil.buildFromQueryDTO(query, ENGLISH));

        assertTrue(result.isEmpty());
    }

    @Test
    void nonLocalizedFiltersStillWork() {
        saveBirds();

        QueryBirdDTO familyQuery = new QueryBirdDTO();
        familyQuery.setFamily("Accipitridae");
        List<Bird> byFamily = birdRepository.findAll(
                BirdSpecificationUtil.buildFromQueryDTO(familyQuery, ENGLISH));
        assertEquals(1, byFamily.size());
        assertEquals("Falco columbarius", byFamily.get(0).getScientificName());

        QueryBirdDTO scientificNameQuery = new QueryBirdDTO();
        scientificNameQuery.setScientificName("Falco");
        List<Bird> byScientificName = birdRepository.findAll(
                BirdSpecificationUtil.buildFromQueryDTO(scientificNameQuery, ENGLISH));
        assertEquals(2, byScientificName.size());
    }

    @Test
    void pagedQueryWithLocalizedFilterCountsCorrectly() {
        saveBirds();

        QueryBirdDTO query = new QueryBirdDTO();
        query.setCommonName("falcon");
        Page<Bird> page = birdRepository.findBy(
                BirdSpecificationUtil.buildFromQueryDTO(query, ENGLISH),
                q -> q.page(PageRequest.of(0, 10, Sort.by("scientificName")))
        );

        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getContent().size());
        assertEquals("Falco peregrinus", page.getContent().get(0).getScientificName());
    }

    private void saveBirds() {
        Bird peregrine = Bird.builder()
                .scientificName("Falco peregrinus")
                .family("Falconidae")
                .conservationStatus(ConservationStatus.LEAST_CONCERN)
                .build();
        peregrine.addTranslation(translation(ENGLISH, "Peregrine Falcon", "Cities", "Pigeons"));
        peregrine.addTranslation(translation(RUSSIAN, "Сапсан", "Города", "Голуби"));

        Bird merlin = Bird.builder()
                .scientificName("Falco columbarius")
                .family("Accipitridae")
                .conservationStatus(ConservationStatus.LEAST_CONCERN)
                .build();
        merlin.addTranslation(translation(ENGLISH, "Merlin", "Open country", "Small birds"));
        merlin.addTranslation(translation(RUSSIAN, "Дербник", "Открытые пространства", "Мелкие птицы"));

        birdRepository.saveAll(List.of(peregrine, merlin));
        entityManager.flush();
        entityManager.clear();
    }

    private BirdTranslation translation(String language, String commonName, String habitat, String diet) {
        BirdTranslation translation = new BirdTranslation();
        translation.setLanguageCode(language);
        translation.setCommonName(commonName);
        translation.setTypicalHabitat(habitat);
        translation.setDiet(diet);
        return translation;
    }
}
