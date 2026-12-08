package org.pileka.bird_service.controller;

import org.junit.jupiter.api.Test;
import org.pileka.bird_service.controller.impl.BirdTranslationControllerImpl;
import org.pileka.bird_service.dto.CreateUpdateBirdTranslationDTO;
import org.pileka.bird_service.i18n.LanguageResolver;
import org.pileka.bird_service.service.BirdService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class BirdTranslationControllerImplTest {

    private final BirdService birdService = mock(BirdService.class);
    private final BirdTranslationControllerImpl controller =
            new BirdTranslationControllerImpl(birdService, new LanguageResolver("en"));

    @Test
    void getTranslationsDelegates() {
        controller.getTranslations(1L);

        verify(birdService).getTranslations(1L);
    }

    @Test
    void getTranslationNormalizesLanguage() {
        controller.getTranslation(1L, "ru-RU");

        verify(birdService).getTranslation(1L, "ru");
    }

    @Test
    void putTranslationNormalizesLanguage() {
        CreateUpdateBirdTranslationDTO dto = new CreateUpdateBirdTranslationDTO();

        controller.putTranslation(1L, "EN", dto);

        verify(birdService).putTranslation(1L, "en", dto);
    }

    @Test
    void deleteTranslationNormalizesLanguage() {
        controller.deleteTranslation(1L, "be-BY");

        verify(birdService).deleteTranslation(1L, "be");
    }

    @Test
    void invalidLanguageIsRejected() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.getTranslation(1L, "english"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(birdService, never()).getTranslation(anyLong(), anyString());
    }

    @Test
    void invalidLanguageIsRejectedOnWrite() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.putTranslation(1L, "!!", new CreateUpdateBirdTranslationDTO()));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(birdService, never()).putTranslation(anyLong(), anyString(), any());
    }
}
