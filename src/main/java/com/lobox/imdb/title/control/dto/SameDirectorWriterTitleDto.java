package com.lobox.imdb.title.control.dto;

import com.lobox.imdb.title.entity.Title;

public record SameDirectorWriterTitleDto(
        String tconst,
        String primaryTitle,
        Integer startYear,
        String personName
) {
    public static SameDirectorWriterTitleDto from(
            Title title,
            String personName
    ) {
        return new SameDirectorWriterTitleDto(
                title.getTconst(),
                title.getPrimaryTitle(),
                title.getStartYear(),
                personName
        );
    }
}
