package org.pileka.bird_service.controller;

import jakarta.validation.Valid;
import org.pileka.bird_service.dto.CreateUpdateBirdTranslationDTO;
import org.pileka.bird_service.dto.ResponseBirdTranslationDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("${api.paths.birds}")
public interface BirdTranslationController {

    @GetMapping(path = "/{id}/translations", produces = "application/json")
    List<ResponseBirdTranslationDTO> getTranslations(@PathVariable long id);

    @GetMapping(path = "/{id}/translations/{language}", produces = "application/json")
    ResponseBirdTranslationDTO getTranslation(@PathVariable long id, @PathVariable String language);

    @PutMapping(path = "/{id}/translations/{language}", produces = "application/json")
    ResponseBirdTranslationDTO putTranslation(@PathVariable long id, @PathVariable String language,
                                              @Valid @RequestBody CreateUpdateBirdTranslationDTO translationDto);

    @DeleteMapping(path = "/{id}/translations/{language}")
    ResponseBirdTranslationDTO deleteTranslation(@PathVariable long id, @PathVariable String language);

}
