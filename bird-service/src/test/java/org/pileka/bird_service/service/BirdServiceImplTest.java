package org.pileka.bird_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.CreateUpdateBirdTranslationDTO;
import org.pileka.bird_service.dto.QueryBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdTranslationDTO;
import org.pileka.bird_service.i18n.LanguageResolver;
import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
import org.pileka.bird_service.mapper.BirdMapper;
import org.pileka.bird_service.model.Bird;
import org.pileka.bird_service.model.BirdTranslation;
import org.pileka.bird_service.model.ConservationStatus;
import org.pileka.bird_service.repository.BirdRepository;
import org.pileka.bird_service.service.impl.BirdServiceImpl;
import org.pileka.bird_service.test_util.BirdTestUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BirdServiceImplTest {

    BirdRepository birdRepository;

    BirdServiceImpl birdService;

    BirdServiceImplTest() {
        birdRepository = mock(BirdRepository.class);
        birdService = new BirdServiceImpl(
                birdRepository,
                Mappers.getMapper(BirdMapper.class),
                new LanguageResolver(BirdTestUtil.ENGLISH)
        );
    }

    @Test
    void createCreates() {
        CreateUpdateBirdDTO createDto = BirdTestUtil.getCreateUpdateBirdDto();

        when(birdRepository.save(any(Bird.class))).thenReturn(BirdTestUtil.getBird());

        BirdTestUtil.assertDtoEqualsModel(
                birdService.create(createDto, BirdTestUtil.ENGLISH),
                BirdTestUtil.getBird(),
                BirdTestUtil.ENGLISH
        );

        verify(birdRepository).save(any(Bird.class));
    }

    @Test
    void createStoresTranslationForRequestedLanguage() {
        CreateUpdateBirdDTO createDto = BirdTestUtil.getCreateUpdateBirdDto();
        ArgumentCaptor<Bird> birdCaptor = ArgumentCaptor.forClass(Bird.class);

        when(birdRepository.save(birdCaptor.capture())).thenReturn(BirdTestUtil.getBird());

        birdService.create(createDto, BirdTestUtil.RUSSIAN);

        Bird saved = birdCaptor.getValue();
        BirdTranslation translation = saved.findTranslation(BirdTestUtil.RUSSIAN).orElseThrow();
        assertEquals(createDto.getCommonName(), translation.getCommonName());
        assertEquals(createDto.getDescription(), translation.getDescription());
        assertEquals(createDto.getTypicalHabitat(), translation.getTypicalHabitat());
        assertEquals(createDto.getDiet(), translation.getDiet());
    }

    @Test
    void getByIdGets() {
        Long birdId = 1L;
        Bird expectedBird = BirdTestUtil.getBird();

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(expectedBird));

        BirdTestUtil.assertDtoEqualsModel(
                birdService.getById(birdId, BirdTestUtil.ENGLISH),
                expectedBird,
                BirdTestUtil.ENGLISH
        );

        verify(birdRepository, times(1)).findById(birdId);
    }

    @Test
    void getByIdFallsBackToDefaultLanguage() {
        Long birdId = 1L;
        Bird expectedBird = BirdTestUtil.getBird();

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(expectedBird));

        BirdTestUtil.assertDtoEqualsModel(
                birdService.getById(birdId, "de"),
                expectedBird,
                BirdTestUtil.ENGLISH
        );
    }

    @Test
    void getByIdThrowsEntityDoesntExistException() {
        Long nonExistentId = 999L;

        when(birdRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(EntityDoesntExistException.class, () -> {
            birdService.getById(nonExistentId, BirdTestUtil.ENGLISH);
        });

        verify(birdRepository, times(1)).findById(nonExistentId);
    }

    @Test
    void getGets() {
        Pageable pageable = PageRequest.of(0, 20);
        QueryBirdDTO queryDto = new QueryBirdDTO();
        List<Bird> birds = List.of(BirdTestUtil.getBird());
        Page<Bird> birdPage = new PageImpl<>(birds, pageable, birds.size());

        when(birdRepository.findBy(
                        Mockito.<PredicateSpecification<Bird>>any(),
                        Mockito.<Function<JpaSpecificationExecutor.SpecificationFluentQuery<Bird>, Page<Bird>>>any())
        ).thenReturn(birdPage);

        Page<ResponseBirdDTO> result = birdService.get(queryDto, pageable, BirdTestUtil.ENGLISH);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        BirdTestUtil.assertDtoEqualsModel(result.getContent().get(0), birds.get(0), BirdTestUtil.ENGLISH);

        verify(birdRepository).findBy(
                Mockito.<PredicateSpecification<Bird>>any(),
                Mockito.<Function<JpaSpecificationExecutor.SpecificationFluentQuery<Bird>, Page<Bird>>>any()
        );
    }

    @Test
    void getGetsEmptyPageWhenNoBirdsExist() {
        Pageable pageable = PageRequest.of(0, 20);
        QueryBirdDTO queryDto = new QueryBirdDTO();
        Page<Bird> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(birdRepository.findBy(
                        Mockito.<PredicateSpecification<Bird>>any(),
                        Mockito.<Function<JpaSpecificationExecutor.SpecificationFluentQuery<Bird>, Page<Bird>>>any())
        ).thenReturn(emptyPage);

        Page<ResponseBirdDTO> result = birdService.get(queryDto, pageable, BirdTestUtil.ENGLISH);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getContent().size());

        verify(birdRepository).findBy(
                Mockito.<PredicateSpecification<Bird>>any(),
                Mockito.<Function<JpaSpecificationExecutor.SpecificationFluentQuery<Bird>, Page<Bird>>>any()
        );
    }

    @Test
    void getGetsWithCustomPageable() {
        Pageable pageable = PageRequest.of(2, 10);
        QueryBirdDTO queryDto = new QueryBirdDTO();
        queryDto.setFamily("Falconidae");
        List<Bird> birds = List.of(BirdTestUtil.getBird());
        Page<Bird> birdPage = new PageImpl<>(birds, pageable, 21);

        when(birdRepository.findBy(
                        Mockito.<PredicateSpecification<Bird>>any(),
                        Mockito.<Function<JpaSpecificationExecutor.SpecificationFluentQuery<Bird>, Page<Bird>>>any())
        ).thenReturn(birdPage);

        Page<ResponseBirdDTO> result = birdService.get(queryDto, pageable, BirdTestUtil.ENGLISH);

        assertNotNull(result);
        assertEquals(21, result.getTotalElements());
        assertEquals(2, result.getNumber());
        assertEquals(10, result.getSize());
        assertEquals(1, result.getContent().size());

        verify(birdRepository).findBy(
                Mockito.<PredicateSpecification<Bird>>any(),
                Mockito.<Function<JpaSpecificationExecutor.SpecificationFluentQuery<Bird>, Page<Bird>>>any()
        );
    }

    @Test
    void updateUpdates() {
        Long birdId = 1L;
        CreateUpdateBirdDTO updateDto = BirdTestUtil.getCreateUpdateBirdDto();
        Bird existingBird = BirdTestUtil.getBird();

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(existingBird));
        when(birdRepository.save(any(Bird.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseBirdDTO result = birdService.update(birdId, updateDto, BirdTestUtil.ENGLISH);

        BirdTestUtil.assertDtoEqualsModel(result, existingBird, BirdTestUtil.ENGLISH);
        verify(birdRepository, times(1)).findById(birdId);
        verify(birdRepository, times(1)).save(any(Bird.class));
    }

    @Test
    void updateUpsertsTranslationForRequestedLanguage() {
        Long birdId = 1L;
        CreateUpdateBirdDTO updateDto = BirdTestUtil.getCreateUpdateBirdDto();
        Bird existingBird = BirdTestUtil.getBird();

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(existingBird));
        when(birdRepository.save(any(Bird.class))).thenAnswer(invocation -> invocation.getArgument(0));

        birdService.update(birdId, updateDto, BirdTestUtil.RUSSIAN);

        BirdTranslation english = existingBird.findTranslation(BirdTestUtil.ENGLISH).orElseThrow();
        BirdTranslation russian = existingBird.findTranslation(BirdTestUtil.RUSSIAN).orElseThrow();
        assertEquals(BirdTestUtil.getEnglishTranslation().getCommonName(), english.getCommonName());
        assertEquals(updateDto.getCommonName(), russian.getCommonName());
        assertEquals(2, existingBird.getTranslations().size());
    }

    @Test
    void updateUpdatesWithPartialData() {
        Long birdId = 1L;
        Bird existingBird = BirdTestUtil.getBird();

        // Create DTO with only some fields updated
        CreateUpdateBirdDTO partialUpdateDto = new CreateUpdateBirdDTO();
        partialUpdateDto.setCommonName("Updated Falcon Name");
        partialUpdateDto.setDiet("Updated diet: Small birds and insects");

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(existingBird));
        when(birdRepository.save(any(Bird.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseBirdDTO result = birdService.update(birdId, partialUpdateDto, BirdTestUtil.ENGLISH);

        // Verify only the provided fields were updated
        assertEquals("Updated Falcon Name", result.getCommonName());
        assertEquals("Updated diet: Small birds and insects", result.getDiet());
        // Verify other fields remained unchanged
        assertEquals(existingBird.getScientificName(), result.getScientificName());
        assertEquals(existingBird.getFamily(), result.getFamily());
        assertEquals(existingBird.getConservationStatus(), result.getConservationStatus());

        verify(birdRepository, times(1)).findById(birdId);
        verify(birdRepository, times(1)).save(any(Bird.class));
    }

    @Test
    void updateThrowsEntityDoesntExistException() {
        Long nonExistentId = 999L;
        CreateUpdateBirdDTO updateDto = BirdTestUtil.getCreateUpdateBirdDto();

        when(birdRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(EntityDoesntExistException.class, () -> {
            birdService.update(nonExistentId, updateDto, BirdTestUtil.ENGLISH);
        });

        verify(birdRepository, times(1)).findById(nonExistentId);
        verify(birdRepository, never()).save(any(Bird.class));
    }

    @Test
    void deleteDeletes() {
        Long birdId = 1L;
        Bird existingBird = BirdTestUtil.getBird();

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(existingBird));
        doNothing().when(birdRepository).delete(existingBird);

        assertDoesNotThrow(() -> birdService.delete(birdId, BirdTestUtil.ENGLISH));

        verify(birdRepository, times(1)).findById(birdId);
        verify(birdRepository, times(1)).delete(existingBird);
    }

    @Test
    void deleteThrowsEntityDoesntExistException() {
        Long nonExistentId = 999L;

        when(birdRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(EntityDoesntExistException.class, () -> {
            birdService.delete(nonExistentId, BirdTestUtil.ENGLISH);
        });

        verify(birdRepository, times(1)).findById(nonExistentId);
        verify(birdRepository, never()).delete(any(Bird.class));
    }

    @Test
    void createCreatesWithNullOptionalFields() {
        CreateUpdateBirdDTO minimalDto = new CreateUpdateBirdDTO();
        minimalDto.setCommonName("Minimal Bird");
        minimalDto.setScientificName("Minimus avis");
        minimalDto.setConservationStatus(ConservationStatus.DATA_DEFICIENT);
        minimalDto.setAverageWingspan(50.0);
        minimalDto.setAverageWeight(200.0);

        Bird savedBird = Bird.builder()
                .id(2L)
                .scientificName(minimalDto.getScientificName())
                .conservationStatus(minimalDto.getConservationStatus())
                .averageWingspan(minimalDto.getAverageWingspan())
                .averageWeight(minimalDto.getAverageWeight())
                .build();
        LocalDateTime now = LocalDateTime.now();
        savedBird.setCreatedAt(now);
        savedBird.setUpdatedAt(now);
        BirdTranslation translation = new BirdTranslation();
        translation.setLanguageCode(BirdTestUtil.ENGLISH);
        translation.setCommonName(minimalDto.getCommonName());
        savedBird.addTranslation(translation);

        when(birdRepository.save(any(Bird.class))).thenReturn(savedBird);

        ResponseBirdDTO result = birdService.create(minimalDto, BirdTestUtil.ENGLISH);

        assertNotNull(result);
        assertEquals(minimalDto.getCommonName(), result.getCommonName());
        assertEquals(minimalDto.getScientificName(), result.getScientificName());
        assertNull(result.getFamily());
        assertNull(result.getTypicalHabitat());
        assertNull(result.getDescription());
        assertNull(result.getImageUrl());
        assertNull(result.getDiet());

        verify(birdRepository, times(1)).save(any(Bird.class));
    }

    @Test
    void getTranslationsReturnsAllLanguagesSorted() {
        Long birdId = 1L;
        Bird bird = BirdTestUtil.getBird();
        bird.addTranslation(BirdTestUtil.getRussianTranslation());

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(bird));

        List<ResponseBirdTranslationDTO> translations = birdService.getTranslations(birdId);

        assertEquals(2, translations.size());
        assertEquals(BirdTestUtil.ENGLISH, translations.get(0).getLanguageCode());
        assertEquals(BirdTestUtil.getEnglishTranslation().getCommonName(), translations.get(0).getCommonName());
        assertEquals(BirdTestUtil.RUSSIAN, translations.get(1).getLanguageCode());
        assertEquals(BirdTestUtil.getRussianTranslation().getCommonName(), translations.get(1).getCommonName());
    }

    @Test
    void getTranslationsThrowsWhenBirdDoesntExist() {
        when(birdRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityDoesntExistException.class, () -> birdService.getTranslations(999L));
    }

    @Test
    void getTranslationReturnsRequestedLanguage() {
        Long birdId = 1L;
        Bird bird = BirdTestUtil.getBird();
        bird.addTranslation(BirdTestUtil.getRussianTranslation());

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(bird));

        ResponseBirdTranslationDTO translation = birdService.getTranslation(birdId, BirdTestUtil.RUSSIAN);

        assertEquals(BirdTestUtil.RUSSIAN, translation.getLanguageCode());
        assertEquals(BirdTestUtil.getRussianTranslation().getCommonName(), translation.getCommonName());
    }

    @Test
    void getTranslationThrowsWhenTranslationDoesntExist() {
        Bird bird = BirdTestUtil.getBird();
        when(birdRepository.findById(1L)).thenReturn(Optional.of(bird));

        assertThrows(EntityDoesntExistException.class,
                () -> birdService.getTranslation(1L, BirdTestUtil.RUSSIAN));
    }

    @Test
    void putTranslationCreatesNewLanguage() {
        Long birdId = 1L;
        Bird bird = BirdTestUtil.getBird();
        CreateUpdateBirdTranslationDTO dto = new CreateUpdateBirdTranslationDTO();
        dto.setCommonName("Сапсан");
        dto.setTypicalHabitat("Города");
        dto.setDescription("Быстрая птица");
        dto.setDiet("Голуби");

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(bird));
        when(birdRepository.save(any(Bird.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseBirdTranslationDTO translation = birdService.putTranslation(birdId, BirdTestUtil.RUSSIAN, dto);

        assertEquals(BirdTestUtil.RUSSIAN, translation.getLanguageCode());
        assertEquals(dto.getCommonName(), translation.getCommonName());
        assertEquals(dto.getTypicalHabitat(), translation.getTypicalHabitat());
        assertEquals(dto.getDescription(), translation.getDescription());
        assertEquals(dto.getDiet(), translation.getDiet());
        assertEquals(2, bird.getTranslations().size());
    }

    @Test
    void putTranslationUpdatesExistingLanguage() {
        Long birdId = 1L;
        Bird bird = BirdTestUtil.getBird();
        CreateUpdateBirdTranslationDTO dto = new CreateUpdateBirdTranslationDTO();
        dto.setCommonName("Peregrine Falcon (updated)");
        dto.setDiet("Small birds");

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(bird));
        when(birdRepository.save(any(Bird.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseBirdTranslationDTO translation = birdService.putTranslation(birdId, BirdTestUtil.ENGLISH, dto);

        assertEquals(BirdTestUtil.ENGLISH, translation.getLanguageCode());
        assertEquals(dto.getCommonName(), translation.getCommonName());
        assertEquals(dto.getDiet(), translation.getDiet());
        assertEquals(1, bird.getTranslations().size());
    }

    @Test
    void putTranslationThrowsWhenBirdDoesntExist() {
        when(birdRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityDoesntExistException.class,
                () -> birdService.putTranslation(999L, BirdTestUtil.RUSSIAN, new CreateUpdateBirdTranslationDTO()));
    }

    @Test
    void deleteTranslationRemovesAndReturnsIt() {
        Long birdId = 1L;
        Bird bird = BirdTestUtil.getBird();
        bird.addTranslation(BirdTestUtil.getRussianTranslation());

        when(birdRepository.findById(birdId)).thenReturn(Optional.of(bird));
        when(birdRepository.save(any(Bird.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseBirdTranslationDTO deleted = birdService.deleteTranslation(birdId, BirdTestUtil.RUSSIAN);

        assertEquals(BirdTestUtil.RUSSIAN, deleted.getLanguageCode());
        assertEquals(BirdTestUtil.getRussianTranslation().getCommonName(), deleted.getCommonName());
        assertTrue(bird.findTranslation(BirdTestUtil.RUSSIAN).isEmpty());
        assertTrue(bird.findTranslation(BirdTestUtil.ENGLISH).isPresent());
    }

    @Test
    void deleteTranslationThrowsWhenTranslationDoesntExist() {
        Bird bird = BirdTestUtil.getBird();
        when(birdRepository.findById(1L)).thenReturn(Optional.of(bird));

        assertThrows(EntityDoesntExistException.class,
                () -> birdService.deleteTranslation(1L, BirdTestUtil.RUSSIAN));
    }

}
