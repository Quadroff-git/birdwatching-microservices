package org.pileka.bird_service.controller;

import jakarta.validation.Valid;
import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.QueryBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RequestMapping("${api.paths.birds}")
public interface BirdController {

    @PostMapping(produces = "application/json")
    ResponseBirdDTO createBird(@Valid @RequestBody CreateUpdateBirdDTO createDto,
                               @RequestHeader(value = HttpHeaders.CONTENT_LANGUAGE, required = false) String contentLanguage);

    @GetMapping(path = "/{id}", produces = "application/json")
    ResponseBirdDTO getBirdById(@PathVariable long id, Locale locale);

    @GetMapping(produces = "application/json")
    Page<ResponseBirdDTO> getBirds(@Valid QueryBirdDTO queryDto,
                                   @PageableDefault(size = 20, sort = "scientificName") Pageable pageable,
                                   Locale locale);

    @PutMapping(path = "/{id}", produces = "application/json")
    ResponseBirdDTO updateBird(@PathVariable long id, @Valid @RequestBody CreateUpdateBirdDTO updateDto,
                               @RequestHeader(value = HttpHeaders.CONTENT_LANGUAGE, required = false) String contentLanguage);

    @DeleteMapping(path = "/{id}")
    ResponseBirdDTO deleteBird(@PathVariable long id, Locale locale);

}
