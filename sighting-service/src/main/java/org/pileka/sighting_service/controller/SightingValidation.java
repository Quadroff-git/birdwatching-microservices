package org.pileka.sighting_service.controller;

import org.pileka.sighting_service.dto.CreateUpdateSightingDTO;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

import java.time.LocalDateTime;

@ControllerAdvice
public class SightingValidation implements Validator {
    @InitBinder
    void configure(WebDataBinder binder) {
        if (binder.getTarget() instanceof CreateUpdateSightingDTO) binder.addValidators(this);
    }

    @Override
    public boolean supports(Class<?> type) {
        return CreateUpdateSightingDTO.class.isAssignableFrom(type);
    }

    @Override
    public void validate(Object target, Errors errors) {
        var dto = (CreateUpdateSightingDTO) target;
        if (dto.getBirdId() == null || dto.getBirdId() < 1) errors.rejectValue("birdId", "invalid");
        if (dto.getUserId() == null || dto.getUserId() < 1) errors.rejectValue("userId", "invalid");
        if (dto.getSightedAt() == null || dto.getSightedAt().isAfter(LocalDateTime.now())) {
            errors.rejectValue("sightedAt", "invalid");
        }
        var point = dto.getLocation();
        if (point != null && (!valid(point.getLatitude(), 90) || !valid(point.getLongitude(), 180))) {
            errors.rejectValue("location", "invalid");
        }
    }

    private boolean valid(Double coordinate, int limit) {
        return coordinate != null && Math.abs(coordinate) <= limit;
    }
}
