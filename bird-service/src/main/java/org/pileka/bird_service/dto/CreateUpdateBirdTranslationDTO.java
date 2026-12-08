package org.pileka.bird_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateUpdateBirdTranslationDTO {

    @NotBlank(message = "Common name is required")
    @Size(min = 2, max = 100, message = "Common name must be between 2 and 100 characters")
    private String commonName;

    @Size(max = 200, message = "Typical habitat must not exceed 200 characters")
    private String typicalHabitat;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @Size(max = 200, message = "Diet description must not exceed 200 characters")
    private String diet;
}
