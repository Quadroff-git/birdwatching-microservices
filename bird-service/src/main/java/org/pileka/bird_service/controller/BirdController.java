package org.pileka.bird_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.QueryBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdDTO;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Birds")
@SecurityRequirement(name = "bearerAuth")
import java.util.Locale;

@RequestMapping("${api.paths.birds}")
public interface BirdController {

    @Operation(summary = "Create a bird", description = "Requires ADMIN or RESEARCHER.")
    @PostMapping(produces = "application/json")
    ResponseBirdDTO createBird(@Valid @RequestBody CreateUpdateBirdDTO createDto,
                               @RequestHeader(value = HttpHeaders.CONTENT_LANGUAGE, required = false) String contentLanguage);

    @Operation(summary = "Get a bird by ID")
    @GetMapping(path = "/{id}", produces = "application/json")
    ResponseBirdDTO getBirdById(@PathVariable long id, Locale locale);

    @Operation(summary = "List birds", description = "Filter by name, family, conservation status, measurements, diet and timestamps. Paginated and sorted by common name by default.")
    @GetMapping(produces = "application/json")
    Page<ResponseBirdDTO> getBirds(@Valid QueryBirdDTO queryDto,
                                   @PageableDefault(size = 20, sort = "scientificName") Pageable pageable,
                                   Locale locale);

    @Operation(summary = "Update a bird", description = "Requires ADMIN or RESEARCHER.")
    @PutMapping(path = "/{id}", produces = "application/json")
    ResponseBirdDTO updateBird(@PathVariable long id, @Valid @RequestBody CreateUpdateBirdDTO updateDto,
                               @RequestHeader(value = HttpHeaders.CONTENT_LANGUAGE, required = false) String contentLanguage);

    @Operation(summary = "Delete a bird", description = "Requires ADMIN or RESEARCHER.")
    @DeleteMapping(path = "/{id}")
    ResponseBirdDTO deleteBird(@PathVariable long id, Locale locale);

}
