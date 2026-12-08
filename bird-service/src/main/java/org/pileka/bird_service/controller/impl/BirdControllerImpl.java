package org.pileka.bird_service.controller.impl;

import lombok.RequiredArgsConstructor;
import org.pileka.bird_service.controller.BirdController;
import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.QueryBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdDTO;
import org.pileka.bird_service.i18n.LanguageResolver;
import org.pileka.bird_service.service.BirdService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Set;

@RequiredArgsConstructor
@RestController
public class BirdControllerImpl implements BirdController {

    private static final Set<String> LOCALIZED_SORT_FIELDS =
            Set.of("commonName", "description", "typicalHabitat", "diet");

    private final BirdService birdService;
    private final LanguageResolver languageResolver;

    @Override
    public ResponseBirdDTO createBird(CreateUpdateBirdDTO createDto, String contentLanguage) {
        return birdService.create(createDto, writeLanguage(contentLanguage));
    }

    @Override
    public ResponseBirdDTO getBirdById(long id, Locale locale) {
        return birdService.getById(id, languageResolver.resolve(locale));
    }

    @Override
    public Page<ResponseBirdDTO> getBirds(QueryBirdDTO queryDto, Pageable pageable, Locale locale) {
        rejectLocalizedSort(pageable);
        return birdService.get(queryDto, pageable, languageResolver.resolve(locale));
    }

    @Override
    public ResponseBirdDTO updateBird(long id, CreateUpdateBirdDTO updateDto, String contentLanguage) {
        return birdService.update(id, updateDto, writeLanguage(contentLanguage));
    }

    @Override
    public ResponseBirdDTO deleteBird(long id, Locale locale) {
        return birdService.delete(id, languageResolver.resolve(locale));
    }

    private String writeLanguage(String contentLanguage) {
        String language = languageResolver.resolveWrite(contentLanguage);
        if (language == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid Content-Language header: " + contentLanguage);
        }
        return language;
    }

    private void rejectLocalizedSort(Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (LOCALIZED_SORT_FIELDS.contains(order.getProperty())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Sorting by localized field '%s' is not supported; use 'scientificName'"
                                .formatted(order.getProperty()));
            }
        });
    }
}
