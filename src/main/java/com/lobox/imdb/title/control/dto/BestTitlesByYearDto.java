package com.lobox.imdb.title.control.dto;

import com.lobox.imdb.title.entity.Title;

public record BestTitlesByYearDto(
        Integer year,
        String tconst,
        String primaryTitle,
        Double averageRating,
        Integer numVotes
) {

    public static BestTitlesByYearDto from(Title title) {
        return new BestTitlesByYearDto(
                title.getStartYear(),
                title.getTconst(),
                title.getPrimaryTitle(),
                title.getAverageRating(),
                title.getNumVotes()
        );
    }
}
