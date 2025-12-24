package com.lobox.imdb.title.control.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class TitleImportDto {

    private String tconst;
    private String titleType;
    private String primaryTitle;
    private String originalTitle;
    private Integer isAdult;
    private Integer startYear;
    private Integer endYear;
    private Integer runtimeMinutes;
    private String genres;
    private Set<String> directors;
    private Set<String> writers;
    private Set<String> actors;
    private Double averageRating;
    private Integer numVotes;

    public TitleImportDto(String tconst, Set<String> directors, Set<String> writers) {
        this.tconst = tconst;
        this.directors = directors;
        this.writers = writers;
    }

    public TitleImportDto(String tconst, String titleType, String primaryTitle, String originalTitle, Integer isAdult, Integer startYear, Integer endYear, Integer runtimeMinutes, String genres) {
        this.tconst = tconst;
        this.titleType = titleType;
        this.primaryTitle = primaryTitle;
        this.originalTitle = originalTitle;
        this.isAdult = isAdult;
        this.startYear = startYear;
        this.endYear = endYear;
        this.runtimeMinutes = runtimeMinutes;
        this.genres = genres;
    }

    public TitleImportDto(String tconst, Set<String> actors) {
        this.tconst = tconst;
        this.actors = actors;
    }

}
