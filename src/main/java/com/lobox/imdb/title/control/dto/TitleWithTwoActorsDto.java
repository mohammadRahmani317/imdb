package com.lobox.imdb.title.control.dto;

import com.lobox.imdb.title.entity.Title;

public record TitleWithTwoActorsDto(
        String tconst,
        String primaryTitle,
        Integer startYear
) {

    public static TitleWithTwoActorsDto from(Title title) {
        return new TitleWithTwoActorsDto(
                title.getTconst(),
                title.getPrimaryTitle(),
                title.getStartYear()
        );

    }
}
