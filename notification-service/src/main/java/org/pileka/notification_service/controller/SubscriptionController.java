package org.pileka.notification_service.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.pileka.notification_service.dto.SubscriptionRequest;
import org.pileka.notification_service.dto.SubscriptionFilter;
import org.pileka.notification_service.dto.ResponseSubscriptionDTO;
import org.pileka.notification_service.service.SubscriptionManager;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.paths.subscriptions}")
@SecurityRequirement(name = "bearerAuth")
public class SubscriptionController {
    private final SubscriptionManager service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseSubscriptionDTO create(@Valid @RequestBody SubscriptionRequest dto, Authentication actor) {
        return service.create(dto, actor);
    }

    @GetMapping
    public Page<ResponseSubscriptionDTO> list(@Valid @ParameterObject SubscriptionFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable page, Authentication actor) {
        return service.get(filter, page, actor);
    }

    @GetMapping("/{id}")
    public ResponseSubscriptionDTO get(@PathVariable long id, Authentication actor) {
        return service.getById(id, actor);
    }

    @DeleteMapping("/{id}")
    public ResponseSubscriptionDTO delete(@PathVariable long id, Authentication actor) {
        return service.delete(id, actor);
    }
}
