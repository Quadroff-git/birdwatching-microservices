package org.pileka.bird_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.CreateUpdateBirdTranslationDTO;
import org.pileka.bird_service.dto.ResponseBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdTranslationDTO;
import org.pileka.bird_service.model.Bird;
import org.pileka.bird_service.model.BirdTranslation;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BirdMapper {

    default ResponseBirdDTO toDto(Bird bird, BirdTranslation translation) {
        if (bird == null) {
            return null;
        }
        if (translation == null) {
            return new ResponseBirdDTO(
                    bird.getId(),
                    null,
                    bird.getScientificName(),
                    bird.getFamily(),
                    bird.getConservationStatus(),
                    null,
                    null,
                    bird.getImageUrl(),
                    bird.getAverageWingspan(),
                    bird.getAverageWeight(),
                    null,
                    bird.getCreatedAt(),
                    bird.getUpdatedAt()
            );
        }
        return toDtoInternal(bird, translation);
    }

    @Mapping(source = "bird.id", target = "id")
    @Mapping(source = "translation.commonName", target = "commonName")
    @Mapping(source = "translation.description", target = "description")
    @Mapping(source = "translation.typicalHabitat", target = "typicalHabitat")
    @Mapping(source = "translation.diet", target = "diet")
    ResponseBirdDTO toDtoInternal(Bird bird, BirdTranslation translation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "translations", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Bird toModel(CreateUpdateBirdDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "translations", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(@MappingTarget Bird bird, CreateUpdateBirdDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bird", ignore = true)
    @Mapping(target = "languageCode", ignore = true)
    BirdTranslation toTranslation(CreateUpdateBirdDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bird", ignore = true)
    @Mapping(target = "languageCode", ignore = true)
    void updateTranslation(@MappingTarget BirdTranslation translation, CreateUpdateBirdDTO dto);

    ResponseBirdTranslationDTO toDto(BirdTranslation translation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bird", ignore = true)
    @Mapping(target = "languageCode", ignore = true)
    BirdTranslation toTranslation(CreateUpdateBirdTranslationDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bird", ignore = true)
    @Mapping(target = "languageCode", ignore = true)
    void updateTranslation(@MappingTarget BirdTranslation translation, CreateUpdateBirdTranslationDTO dto);
}
