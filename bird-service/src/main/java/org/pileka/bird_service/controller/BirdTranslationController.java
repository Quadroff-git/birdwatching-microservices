package org.pileka.bird_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.pileka.bird_service.dto.CreateUpdateBirdTranslationDTO;
import org.pileka.bird_service.dto.ResponseBirdTranslationDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Bird Translations")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("${api.paths.birds}")
public interface BirdTranslationController {

    @Operation(summary = "List bird translations")
    @GetMapping(path = "/{id}/translations", produces = "application/json")
    List<ResponseBirdTranslationDTO> getTranslations(@PathVariable long id);

    @Operation(summary = "Get a bird translation")
    @GetMapping(path = "/{id}/translations/{language}", produces = "application/json")
    ResponseBirdTranslationDTO getTranslation(@PathVariable long id, @PathVariable String language);

    @Operation(summary = "Create or replace a bird translation", description = "Requires ADMIN or RESEARCHER.")
    @PutMapping(path = "/{id}/translations/{language}", produces = "application/json")
    ResponseBirdTranslationDTO putTranslation(@PathVariable long id, @PathVariable String language,
                                              @Valid @RequestBody CreateUpdateBirdTranslationDTO translationDto);

    @Operation(summary = "Delete a bird translation", description = "Requires ADMIN or RESEARCHER.")
    @DeleteMapping(path = "/{id}/translations/{language}")
    ResponseBirdTranslationDTO deleteTranslation(@PathVariable long id, @PathVariable String language);

}
