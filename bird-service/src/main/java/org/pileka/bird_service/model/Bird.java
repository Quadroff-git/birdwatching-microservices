package org.pileka.bird_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "birds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bird {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String scientificName;

    private String family;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ConservationStatus conservationStatus;

    private String imageUrl;

    private Double averageWingspan; // in cm

    private Double averageWeight; // in grams

    @OneToMany(mappedBy = "bird", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 32)
    @Builder.Default
    private List<BirdTranslation> translations = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public void addTranslation(BirdTranslation translation) {
        translation.setBird(this);
        this.translations.add(translation);
    }

    public void removeTranslation(BirdTranslation translation) {
        this.translations.remove(translation);
        translation.setBird(null);
    }

    public Optional<BirdTranslation> findTranslation(String languageCode) {
        return translations.stream()
                .filter(translation -> languageCode != null && languageCode.equals(translation.getLanguageCode()))
                .findFirst();
    }

    public void touch() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null) return false;
        if (this == o) return true;

        if (o instanceof Bird that) {
            return this.id != null && this.id.equals(that.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}