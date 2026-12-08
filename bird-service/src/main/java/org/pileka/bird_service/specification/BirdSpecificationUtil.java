package org.pileka.bird_service.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.experimental.UtilityClass;
import org.pileka.bird_service.dto.QueryBirdDTO;
import org.pileka.bird_service.model.Bird;
import org.pileka.bird_service.model.BirdTranslation;
import org.pileka.bird_service.model.Bird_;
import org.pileka.bird_service.model.ConservationStatus;
import org.springframework.data.jpa.domain.PredicateSpecification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@UtilityClass
public class BirdSpecificationUtil {

    // Individual specification methods

    public PredicateSpecification<Bird> scientificNameContains(String scientificName) {
        return (from, builder) ->
                scientificName == null ? builder.conjunction() :
                        builder.like(builder.lower(from.get(Bird_.scientificName)),
                                "%" + scientificName.toLowerCase(Locale.ROOT) + "%");
    }

    public PredicateSpecification<Bird> familyContains(String family) {
        return (from, builder) ->
                family == null ? builder.conjunction() :
                        builder.like(builder.lower(from.get(Bird_.family)),
                                "%" + family.toLowerCase(Locale.ROOT) + "%");
    }

    public PredicateSpecification<Bird> conservationStatusEquals(ConservationStatus status) {
        return (from, builder) ->
                status == null ? builder.conjunction() :
                        builder.equal(from.get(Bird_.conservationStatus), status);
    }

    // Split wingspan methods
    public PredicateSpecification<Bird> wingspanAbove(Double min) {
        return (from, builder) ->
                min == null ? builder.conjunction() :
                        builder.greaterThanOrEqualTo(from.get(Bird_.averageWingspan), min);
    }

    public PredicateSpecification<Bird> wingspanBelow(Double max) {
        return (from, builder) ->
                max == null ? builder.conjunction() :
                        builder.lessThanOrEqualTo(from.get(Bird_.averageWingspan), max);
    }

    // Split weight methods
    public PredicateSpecification<Bird> weightAbove(Double min) {
        return (from, builder) ->
                min == null ? builder.conjunction() :
                        builder.greaterThanOrEqualTo(from.get(Bird_.averageWeight), min);
    }

    public PredicateSpecification<Bird> weightBelow(Double max) {
        return (from, builder) ->
                max == null ? builder.conjunction() :
                        builder.lessThanOrEqualTo(from.get(Bird_.averageWeight), max);
    }

    public PredicateSpecification<Bird> createdAfter(LocalDateTime date) {
        return (from, builder) ->
                date == null ? builder.conjunction() :
                        builder.greaterThanOrEqualTo(from.get(Bird_.createdAt), date);
    }

    public PredicateSpecification<Bird> createdBefore(LocalDateTime date) {
        return (from, builder) ->
                date == null ? builder.conjunction() :
                        builder.lessThanOrEqualTo(from.get(Bird_.createdAt), date);
    }

    public PredicateSpecification<Bird> updatedAfter(LocalDateTime date) {
        return (from, builder) ->
                date == null ? builder.conjunction() :
                        builder.greaterThanOrEqualTo(from.get(Bird_.updatedAt), date);
    }

    public PredicateSpecification<Bird> updatedBefore(LocalDateTime date) {
        return (from, builder) ->
                date == null ? builder.conjunction() :
                        builder.lessThanOrEqualTo(from.get(Bird_.updatedAt), date);
    }

    /**
     * Matches the free-text filters against the translation of the requested language.
     * All localized filters share a single join so they must match the same translation row.
     */
    public PredicateSpecification<Bird> localizedTextMatches(QueryBirdDTO query, String language) {
        return (from, builder) -> {
            if (query.getCommonName() == null && query.getTypicalHabitat() == null && query.getDiet() == null) {
                return builder.conjunction();
            }

            Join<Bird, BirdTranslation> translation = from.join("translations", JoinType.LEFT);
            translation.on(builder.equal(translation.get("languageCode"), language));

            List<Predicate> predicates = new ArrayList<>();
            if (query.getCommonName() != null) {
                predicates.add(builder.like(builder.lower(translation.get("commonName")),
                        "%" + query.getCommonName().toLowerCase(Locale.ROOT) + "%"));
            }
            if (query.getTypicalHabitat() != null) {
                predicates.add(builder.like(builder.lower(translation.get("typicalHabitat")),
                        "%" + query.getTypicalHabitat().toLowerCase(Locale.ROOT) + "%"));
            }
            if (query.getDiet() != null) {
                predicates.add(builder.like(builder.lower(translation.get("diet")),
                        "%" + query.getDiet().toLowerCase(Locale.ROOT) + "%"));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    // Complete specification builder from QueryBirdDTO
    public PredicateSpecification<Bird> buildFromQueryDTO(QueryBirdDTO query, String language) {
        if (query == null) {
            return (from, builder) -> builder.conjunction();
        }

        return PredicateSpecification
                .where(scientificNameContains(query.getScientificName()))
                .and(familyContains(query.getFamily()))
                .and(conservationStatusEquals(query.getConservationStatus()))
                .and(wingspanAbove(query.getMinWingspan()))
                .and(wingspanBelow(query.getMaxWingspan()))
                .and(weightAbove(query.getMinWeight()))
                .and(weightBelow(query.getMaxWeight()))
                .and(localizedTextMatches(query, language))
                .and(createdAfter(query.getCreatedAfter()))
                .and(createdBefore(query.getCreatedBefore()))
                .and(updatedAfter(query.getUpdatedAfter()))
                .and(updatedBefore(query.getUpdatedBefore()));
    }
}
