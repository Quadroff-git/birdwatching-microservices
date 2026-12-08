package org.pileka.bird_service.service;

import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.CreateUpdateBirdTranslationDTO;
import org.pileka.bird_service.dto.QueryBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdTranslationDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;


public interface BirdService {

    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    ResponseBirdDTO create(CreateUpdateBirdDTO createDto, String language);

    ResponseBirdDTO getById(long id, String language);

    Page<ResponseBirdDTO> get(QueryBirdDTO queryDto, Pageable pageable, String language);

    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    ResponseBirdDTO update(long id, CreateUpdateBirdDTO updateDto, String language);

    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    ResponseBirdDTO delete(long id, String language);

    List<ResponseBirdTranslationDTO> getTranslations(long id);

    ResponseBirdTranslationDTO getTranslation(long id, String language);

    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    ResponseBirdTranslationDTO putTranslation(long id, String language, CreateUpdateBirdTranslationDTO translationDto);

    @PreAuthorize("hasAnyRole('ADMIN', 'RESEARCHER')")
    ResponseBirdTranslationDTO deleteTranslation(long id, String language);

}
