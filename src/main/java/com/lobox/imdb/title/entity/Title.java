package com.lobox.imdb.title.entity;


import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "titles",
        indexes = {
                @Index(name = "idx_title_startyear_rating_votes", columnList = "start_year, average_rating, num_votes"),
                @Index(name = "idx_title_genres", columnList = "genres")
        } )
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Title {

    @Id
    @Column(name = "tconst", length = 20)
    private String tconst;

    @Column(name = "title_type")
    private String titleType;

    @Column(name = "primary_title")
    private String primaryTitle;

    @Column(name = "original_title")
    private String originalTitle;

    @Column(name = "is_adult")
    private Integer isAdult;

    @Column(name = "start_year")
    private Integer startYear;

    @Column(name = "end_year")
    private Integer endYear;

    @Column(name = "runtime_minutes")
    private Integer runtimeMinutes;

    @Column(name = "genres")
    private String genres;

    @Column(name = "average_rating")
    private Double averageRating;

    @Column(name = "num_votes")
    private Integer numVotes;

    // ===== Crew =====
    @ElementCollection
    @CollectionTable(
            name = "title_directors",
            joinColumns = @JoinColumn(name = "tconst"),
            indexes = {
                    @Index(name = "idx_title_directors", columnList = "tconst,director_nconst")
            }
    )
    @Column(name = "director_nconst")
    private Set<String> directors = new HashSet<>();

    @ElementCollection
    @CollectionTable(
            name = "title_writers",
            joinColumns = @JoinColumn(name = "tconst"),
            indexes = {
                    @Index(name = "idx_title_writers", columnList = "tconst,writer_nconst")
            }
    )
    @Column(name = "writer_nconst")
    @Builder.Default
    private Set<String> writers = new HashSet<>();

    // ===== Actors =====
    @ElementCollection
    @CollectionTable(
            name = "title_actors",
            joinColumns = @JoinColumn(name = "tconst"),
            indexes = {
                    @Index(name = "idx_title_actors", columnList = "tconst,actor_nconst")
            }
    )
    @Column(name = "actor_nconst")
    @Builder.Default
    private Set<String> actors = new HashSet<>();
}

