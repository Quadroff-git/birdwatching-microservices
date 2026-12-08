package org.pileka.bird_service.controller;

import org.junit.jupiter.api.Test;
import org.pileka.bird_service.controller.impl.BirdControllerImpl;
import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.QueryBirdDTO;
import org.pileka.bird_service.i18n.LanguageResolver;
import org.pileka.bird_service.service.BirdService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BirdControllerImplTest {

    private final BirdService birdService = mock(BirdService.class);
    private final BirdControllerImpl controller =
            new BirdControllerImpl(birdService, new LanguageResolver("en"));

    @Test
    void createUsesContentLanguage() {
        CreateUpdateBirdDTO dto = new CreateUpdateBirdDTO();

        controller.createBird(dto, "ru-RU");

        verify(birdService).create(dto, "ru");
    }

    @Test
    void createWithoutContentLanguageUsesDefault() {
        CreateUpdateBirdDTO dto = new CreateUpdateBirdDTO();

        controller.createBird(dto, null);

        verify(birdService).create(dto, "en");
    }

    @Test
    void createRejectsInvalidContentLanguage() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.createBird(new CreateUpdateBirdDTO(), "english"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(birdService, never()).create(any(), anyString());
    }

    @Test
    void updateUsesContentLanguage() {
        CreateUpdateBirdDTO dto = new CreateUpdateBirdDTO();

        controller.updateBird(1L, dto, "be");

        verify(birdService).update(1L, dto, "be");
    }

    @Test
    void readsUseAcceptLanguage() {
        controller.getBirdById(1L, Locale.forLanguageTag("ru-RU"));
        controller.deleteBird(1L, Locale.forLanguageTag("en-US"));

        verify(birdService).getById(1L, "ru");
        verify(birdService).delete(1L, "en");
    }

    @Test
    void getBirdsRejectsSortByLocalizedField() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("commonName"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.getBirds(new QueryBirdDTO(), pageable, Locale.ENGLISH));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(birdService, never()).get(any(), any(), anyString());
    }

    @Test
    void getBirdsAllowsLanguageNeutralSort() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("scientificName"));
        when(birdService.get(any(), any(), anyString())).thenReturn(Page.empty());

        controller.getBirds(new QueryBirdDTO(), pageable, Locale.ENGLISH);

        verify(birdService).get(any(), any(), anyString());
    }
}
