package org.pileka.bird_service.controller.impl;

import lombok.RequiredArgsConstructor;
import org.pileka.bird_service.controller.BirdTranslationController;
import org.pileka.bird_service.dto.CreateUpdateBirdTranslationDTO;
import org.pileka.bird_service.dto.ResponseBirdTranslationDTO;
import org.pileka.bird_service.i18n.LanguageResolver;
import org.pileka.bird_service.service.BirdService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RequiredArgsConstructor
@RestController
public class BirdTranslationControllerImpl implements BirdTranslationController {

    private final BirdService birdService;
    private final LanguageResolver languageResolver;

    @Override
    public List<ResponseBirdTranslationDTO> getTranslations(long id) {
        return birdService.getTranslations(id);
    }

    @Override
    public ResponseBirdTranslationDTO getTranslation(long id, String language) {
        return birdService.getTranslation(id, requireLanguage(language));
    }

    @Override
    public ResponseBirdTranslationDTO putTranslation(long id, String language,
                                                     CreateUpdateBirdTranslationDTO translationDto) {
        return birdService.putTranslation(id, requireLanguage(language), translationDto);
    }

    @Override
    public ResponseBirdTranslationDTO deleteTranslation(long id, String language) {
        return birdService.deleteTranslation(id, requireLanguage(language));
    }

    private String requireLanguage(String language) {
        String normalized = languageResolver.normalize(language);
        if (normalized == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid language tag: " + language);
        }
        return normalized;
    }
}
