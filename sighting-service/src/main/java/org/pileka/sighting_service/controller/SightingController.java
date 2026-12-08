package org.pileka.sighting_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.pileka.sighting_service.dto.CreateUpdateSightingDTO;
import org.pileka.sighting_service.dto.QuerySightingDTO;
import org.pileka.sighting_service.dto.ResponseSightingDTO;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Sightings")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("${api.paths.sightings}")
public interface SightingController {
    
    @Operation(summary = "Create a sighting", description = "Verifies the referenced bird and user, then publishes the sighting to RabbitMQ. The authenticated user must match the supplied userId unless ADMIN.")
    @PostMapping(produces = "application/json")
    ResponseSightingDTO createSighting(@Valid @RequestBody CreateUpdateSightingDTO createDto);

    @Operation(summary = "Get a sighting by ID")
    @GetMapping(path = "/{id}", produces = "application/json")
    ResponseSightingDTO getSightingById(@PathVariable long id);

    @Operation(summary = "List sightings", description = "Filter by user, bird and sighting date range. Paginated and sorted by ID by default.")
    @GetMapping(produces = "application/json")
    Page<ResponseSightingDTO> getSightings(@Valid @ParameterObject QuerySightingDTO queryDto,
                                   @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable);

    @Operation(summary = "Update a sighting", description = "Verifies the referenced bird and user. The authenticated user must match the supplied userId unless ADMIN.")
    @PutMapping(path = "/{id}", produces = "application/json")
    ResponseSightingDTO updateSighting(@PathVariable long id, @Valid @RequestBody CreateUpdateSightingDTO updateDto);

    @Operation(summary = "Delete a sighting")
    @DeleteMapping(path = "/{id}")
    ResponseSightingDTO deleteSighting(@PathVariable long id);
}
