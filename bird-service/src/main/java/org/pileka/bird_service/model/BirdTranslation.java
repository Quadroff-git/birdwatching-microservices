package org.pileka.bird_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bird_translations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_bird_translation_bird_language",
                        columnNames = {"bird_id", "language_code"}),
                @UniqueConstraint(name = "uk_bird_translation_language_common_name",
                        columnNames = {"language_code", "common_name"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BirdTranslation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bird_id", nullable = false)
    private Bird bird;

    @Column(name = "language_code", nullable = false, length = 20)
    private String languageCode;

    @Column(nullable = false, length = 100)
    private String commonName;

    @Column(length = 1000)
    private String description;

    @Column(length = 200)
    private String typicalHabitat;

    @Column(length = 200)
    private String diet;
}
