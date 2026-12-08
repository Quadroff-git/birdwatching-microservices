package org.pileka.bird_service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.CreateUpdateBirdTranslationDTO;
import org.pileka.bird_service.dto.QueryBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdTranslationDTO;
import org.pileka.bird_service.i18n.LanguageResolver;
import org.pileka.bird_service.mapper.BirdMapper;
import org.pileka.bird_service.model.Bird;
import org.pileka.bird_service.model.BirdTranslation;
import org.pileka.bird_service.repository.BirdRepository;
import org.pileka.bird_service.service.BirdService;
import org.pileka.bird_service.specification.BirdSpecificationUtil;
import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BirdServiceImpl implements BirdService {

    private final BirdRepository birdRepository;
    private final BirdMapper birdMapper;
    private final LanguageResolver languageResolver;

    @Override
    @Transactional
    public ResponseBirdDTO create(CreateUpdateBirdDTO createDto, String language) {
        log.info("Creating bird: commonName='{}' language='{}'", createDto.getCommonName(), language);
        Bird bird = birdMapper.toModel(createDto);
        BirdTranslation translation = birdMapper.toTranslation(createDto);
        translation.setLanguageCode(language);
        bird.addTranslation(translation);

        Bird saved = birdRepository.save(bird);
        ResponseBirdDTO created = birdMapper.toDto(saved, languageResolver.select(saved, language));
        log.info("Bird created: id={} commonName='{}' language='{}'",
                created.getId(), created.getCommonName(), language);
        return created;
    }

    @Override
    public ResponseBirdDTO getById(long id, String language) {
        log.debug("Fetching bird: id={} language='{}'", id, language);
        Bird bird = findByIdOrThrow(id,
                "Bird with id %d doesn't exist and can't be fetched.".formatted(id)
        );
        return birdMapper.toDto(bird, languageResolver.select(bird, language));
    }

    @Override
    public Page<ResponseBirdDTO> get(QueryBirdDTO queryDto, Pageable pageable, String language) {
        log.debug("Listing birds: query={} page={} language='{}'", queryDto, pageable, language);
        Page<ResponseBirdDTO> page = birdRepository.findBy(
                BirdSpecificationUtil.buildFromQueryDTO(queryDto, language),
                p -> p.page(pageable)
        ).map(bird -> birdMapper.toDto(bird, languageResolver.select(bird, language)));
        log.debug("Listed birds: total={}", page.getTotalElements());
        return page;
    }

    @Override
    @Transactional
    public ResponseBirdDTO update(long id, CreateUpdateBirdDTO updateDto, String language) {
        log.info("Updating bird: id={} language='{}'", id, language);
        Bird bird = findByIdOrThrow(id,
                "Bird with id %d doesn't exist and can't be updated.".formatted(id)
        );

        birdMapper.update(bird, updateDto);
        BirdTranslation translation = bird.findTranslation(language)
                .orElseGet(() -> {
                    BirdTranslation createdTranslation = new BirdTranslation();
                    createdTranslation.setLanguageCode(language);
                    bird.addTranslation(createdTranslation);
                    return createdTranslation;
                });
        birdMapper.updateTranslation(translation, updateDto);
        bird.touch();
        birdRepository.save(bird);

        ResponseBirdDTO updated = birdMapper.toDto(bird, languageResolver.select(bird, language));
        log.info("Bird updated: id={} language='{}'", id, language);
        return updated;
    }

    @Override
    @Transactional
    public ResponseBirdDTO delete(long id, String language) {
        log.info("Deleting bird: id={} language='{}'", id, language);
        Bird bird = findByIdOrThrow(id,
                "Bird with id %d doesn't exist and can't be deleted.".formatted(id)
        );
        ResponseBirdDTO deleted = birdMapper.toDto(bird, languageResolver.select(bird, language));
        birdRepository.delete(bird);
        log.info("Bird deleted: id={}", id);
        return deleted;
    }

    @Override
    public List<ResponseBirdTranslationDTO> getTranslations(long id) {
        log.debug("Fetching translations: birdId={}", id);
        Bird bird = findByIdOrThrow(id,
                "Bird with id %d doesn't exist and can't be fetched.".formatted(id)
        );
        return bird.getTranslations().stream()
                .sorted(Comparator.comparing(BirdTranslation::getLanguageCode))
                .map(birdMapper::toDto)
                .toList();
    }

    @Override
    public ResponseBirdTranslationDTO getTranslation(long id, String language) {
        log.debug("Fetching translation: birdId={} language='{}'", id, language);
        Bird bird = findByIdOrThrow(id,
                "Bird with id %d doesn't exist and can't be fetched.".formatted(id)
        );
        return birdMapper.toDto(findTranslationOrThrow(bird, language));
    }

    @Override
    @Transactional
    public ResponseBirdTranslationDTO putTranslation(long id, String language, CreateUpdateBirdTranslationDTO translationDto) {
        log.info("Upserting translation: birdId={} language='{}'", id, language);
        Bird bird = findByIdOrThrow(id,
                "Bird with id %d doesn't exist and can't be updated.".formatted(id)
        );
        BirdTranslation translation = bird.findTranslation(language)
                .orElseGet(() -> {
                    BirdTranslation createdTranslation = new BirdTranslation();
                    createdTranslation.setLanguageCode(language);
                    bird.addTranslation(createdTranslation);
                    return createdTranslation;
                });
        birdMapper.updateTranslation(translation, translationDto);
        bird.touch();
        birdRepository.save(bird);
        log.info("Translation upserted: birdId={} language='{}'", id, language);
        return birdMapper.toDto(translation);
    }

    @Override
    @Transactional
    public ResponseBirdTranslationDTO deleteTranslation(long id, String language) {
        log.info("Deleting translation: birdId={} language='{}'", id, language);
        Bird bird = findByIdOrThrow(id,
                "Bird with id %d doesn't exist and can't be updated.".formatted(id)
        );
        BirdTranslation translation = findTranslationOrThrow(bird, language);
        ResponseBirdTranslationDTO deleted = birdMapper.toDto(translation);
        bird.removeTranslation(translation);
        bird.touch();
        birdRepository.save(bird);
        log.info("Translation deleted: birdId={} language='{}'", id, language);
        return deleted;
    }

    private BirdTranslation findTranslationOrThrow(Bird bird, String language) {
        return bird.findTranslation(language)
                .orElseThrow(() -> new EntityDoesntExistException(
                        "Translation for language '%s' of bird with id %d doesn't exist."
                                .formatted(language, bird.getId())
                ));
    }

    private Bird findByIdOrThrow(long id, String exceptionMsg) {
        return birdRepository.findById(id)
                .orElseThrow(() -> new EntityDoesntExistException(exceptionMsg));
    }
}
