package org.pileka.sighting_service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pileka.birdwatching_exception_commons.exception.EntityDoesntExistException;
import org.pileka.birdwatching_exception_commons.exception.ReferredEntityDoesntExistException;
import org.pileka.birdwatching_inter_service_clients_commons.client.BirdClient;
import org.pileka.birdwatching_inter_service_clients_commons.client.UserClient;
import org.pileka.sighting_service.dto.CreateUpdateSightingDTO;
import org.pileka.sighting_service.dto.QuerySightingDTO;
import org.pileka.sighting_service.dto.ResponseSightingDTO;
import org.pileka.sighting_service.mapper.SightingMapper;
import org.pileka.sighting_service.model.Sighting;
import org.pileka.sighting_service.publisher.SightingPublisher;
import org.pileka.sighting_service.repository.SightingRepository;
import org.pileka.sighting_service.service.SightingService;
import org.pileka.sighting_service.specification.SightingSpecificationUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SightingServiceImpl implements SightingService {

    private final SightingRepository sightingRepository;
    private final SightingMapper sightingMapper;
    private final BirdClient birdClient;
    private final UserClient userClient;
    private final SightingPublisher sightingPublisher;

    @Override
    public ResponseSightingDTO create(CreateUpdateSightingDTO createDto) {
        log.info("Creating sighting: birdId={} userId={}", createDto.getBirdId(), createDto.getUserId());
        checkIdReferences(createDto);

        ResponseSightingDTO responseDto = sightingMapper.toDto(
                sightingRepository.save(
                        sightingMapper.toModel(createDto)
                )
        );
        log.debug("Sighting persisted: id={}", responseDto.getId());

        // If we reach this point we can assume the sighting was persisted
        sightingPublisher.publish(responseDto);
        log.info("Sighting created: id={} birdId={} userId={}",
                responseDto.getId(), responseDto.getBirdId(), responseDto.getUserId());
        return responseDto;
    }

    @Override
    public ResponseSightingDTO getById(long id) {
        log.debug("Fetching sighting: id={}", id);
        return sightingMapper.toDto(
                sightingRepository.findById(id).orElseThrow(
                        () -> new EntityDoesntExistException("Sighting with id %d doesn't exist and can't be fetched."
                                .formatted(id)
                        )
                )
        );
    }

    @Override
    public Page<ResponseSightingDTO> get(QuerySightingDTO queryDto, Pageable pageable) {
        log.debug("Listing sightings: query={} page={}", queryDto, pageable);
        Page<ResponseSightingDTO> page = sightingRepository.findBy(
                SightingSpecificationUtil.buildFromQueryDTO(queryDto),
                p -> p.page(pageable)
        ).map(sightingMapper::toDto);
        log.debug("Listed sightings: total={}", page.getTotalElements());
        return page;
    }

    @Override
    public ResponseSightingDTO update(long id, CreateUpdateSightingDTO updateDto) {
        log.info("Updating sighting: id={}", id);
        checkIdReferences(updateDto);

        Sighting sighting = sightingRepository.findById(id).orElseThrow(
                () -> new EntityDoesntExistException("Sighting with id %d doesn't exist and can't be updated"
                    .formatted(id)
                )
        );

        sightingMapper.update(sighting, updateDto);
        sightingRepository.save(sighting);
        ResponseSightingDTO updated = sightingMapper.toDto(sighting);
        log.info("Sighting updated: id={}", id);
        return updated;
    }

    @Override
    public ResponseSightingDTO delete(long id) {
        log.info("Deleting sighting: id={}", id);
        Sighting sighting = sightingRepository.findById(id).orElseThrow(
                () -> new EntityDoesntExistException("Sighting with id %d doesn't exist and can't be deleted"
                        .formatted(id)
                )
        );

        sightingRepository.delete(sighting);
        ResponseSightingDTO deleted = sightingMapper.toDto(sighting);
        log.info("Sighting deleted: id={}", id);
        return deleted;
    }

    private void checkIdReferences(CreateUpdateSightingDTO dto) {
        log.debug("Verifying referenced entities: birdId={} userId={}", dto.getBirdId(), dto.getUserId());
        if (!userClient.userExists(dto.getUserId())) {
            throw new ReferredEntityDoesntExistException(
                    "User with id %d doesn't exist".formatted(dto.getUserId())
            );
        }

        if (!birdClient.birdExists(dto.getBirdId())) {
            throw new ReferredEntityDoesntExistException(
                    "Bird with id %d doesn't exist".formatted(dto.getBirdId())
            );
        }
    }

}
