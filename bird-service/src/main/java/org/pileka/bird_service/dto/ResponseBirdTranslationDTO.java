package org.pileka.bird_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResponseBirdTranslationDTO {
    private String languageCode;

    private String commonName;

    private String typicalHabitat;

    private String description;

    private String diet;
}
