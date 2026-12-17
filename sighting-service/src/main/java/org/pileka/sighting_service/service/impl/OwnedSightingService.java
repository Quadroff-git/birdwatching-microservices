package org.pileka.sighting_service.service.impl;

import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
import org.pileka.birdwatching_inter_service_clients_commons.client.BirdClient;
import org.pileka.birdwatching_inter_service_clients_commons.client.UserClient;
import org.pileka.sighting_service.dto.CreateUpdateSightingDTO;
import org.pileka.sighting_service.dto.ResponseSightingDTO;
import org.pileka.sighting_service.mapper.SightingMapper;
import org.pileka.sighting_service.publisher.SightingPublisher;
import org.pileka.sighting_service.repository.SightingRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Primary
@Service
public class OwnedSightingService extends SightingServiceImpl {
    private final SightingRepository sightings;

    public OwnedSightingService(SightingRepository sightings, SightingMapper mapper, BirdClient birds,
                                UserClient users, SightingPublisher publisher) {
        super(sightings, mapper, birds, users, publisher);
        this.sightings = sightings;
    }

    @Override
    @PreAuthorize("authentication.name == #dto.userId.toString() || hasRole('ADMIN')")
    public ResponseSightingDTO update(long id, CreateUpdateSightingDTO dto) {
        checkOwner(id);
        return super.update(id, dto);
    }

    @Override
    @PreAuthorize("isAuthenticated()")
    public ResponseSightingDTO delete(long id) {
        checkOwner(id);
        return super.delete(id);
    }

    private void checkOwner(long id) {
        var sighting = sightings.findById(id)
                .orElseThrow(() -> new EntityDoesntExistException("Sighting not found"));
        var actor = SecurityContextHolder.getContext().getAuthentication();
        if (!sighting.getUserId().toString().equals(actor.getName())
                && actor.getAuthorities().stream().noneMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            throw new AccessDeniedException("Only the observer or an administrator can edit this sighting");
        }
    }
}
