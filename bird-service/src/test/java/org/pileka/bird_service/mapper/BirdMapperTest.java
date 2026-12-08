package org.pileka.bird_service.mapper;


import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.pileka.bird_service.dto.CreateUpdateBirdDTO;
import org.pileka.bird_service.dto.ResponseBirdDTO;
import org.pileka.bird_service.model.Bird;
import org.pileka.bird_service.model.BirdTranslation;
import org.pileka.bird_service.test_util.BirdTestUtil;


public class BirdMapperTest {

    BirdMapper birdMapper;

    BirdMapperTest() {
        this.birdMapper = Mappers.getMapper(BirdMapper.class);
    }

    @Test
    void toDtoMapsCorrectly() {
        Bird bird = BirdTestUtil.getBird();
        BirdTranslation translation = BirdTestUtil.getEnglishTranslation();

        ResponseBirdDTO dto = birdMapper.toDto(bird, translation);

        BirdTestUtil.assertDtoEqualsModel(dto, bird, translation);
    }

    @Test
    void toDtoMapsBaseFieldsWhenTranslationIsNull() {
        Bird bird = BirdTestUtil.getBird();

        ResponseBirdDTO dto = birdMapper.toDto(bird, null);

        BirdTestUtil.assertDtoEqualsModel(dto, bird, (BirdTranslation) null);
    }

    @Test
    void toModelMapsCorrectly() {
        CreateUpdateBirdDTO dto = BirdTestUtil.getCreateUpdateBirdDto();

        Bird bird = birdMapper.toModel(dto);

        BirdTestUtil.assertModelEqualsDto(bird, dto);
    }

    @Test
    void toTranslationMapsCorrectly() {
        CreateUpdateBirdDTO dto = BirdTestUtil.getCreateUpdateBirdDto();

        BirdTranslation translation = birdMapper.toTranslation(dto);

        BirdTestUtil.assertTranslationEqualsDto(translation, dto);
    }

    @Test
    void updateMapsBaseFieldsOnly() {
        Bird bird = BirdTestUtil.getBird();
        CreateUpdateBirdDTO dto = BirdTestUtil.getCreateUpdateBirdDto();
        dto.setScientificName("Falco columbarius");
        dto.setFamily("Falconidae");

        birdMapper.update(bird, dto);

        BirdTestUtil.assertModelEqualsDto(bird, dto);
        // Existing translations are untouched by the base-field update.
        org.junit.jupiter.api.Assertions.assertEquals(1, bird.getTranslations().size());
        org.junit.jupiter.api.Assertions.assertEquals(
                BirdTestUtil.getEnglishTranslation().getCommonName(),
                bird.findTranslation(BirdTestUtil.ENGLISH).orElseThrow().getCommonName()
        );
    }

    @Test
    void updateTranslationMapsAllTextFields() {
        BirdTranslation translation = BirdTestUtil.getEnglishTranslation();
        CreateUpdateBirdDTO dto = BirdTestUtil.getCreateUpdateBirdDto();
        dto.setCommonName("Peregrine Falcon (updated)");
        dto.setDiet("Small birds");

        birdMapper.updateTranslation(translation, dto);

        BirdTestUtil.assertTranslationEqualsDto(translation, dto);
    }

}
