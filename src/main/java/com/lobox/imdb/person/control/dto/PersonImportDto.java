package com.lobox.imdb.person.control.dto;

import com.lobox.imdb.person.entity.Person;

public record PersonImportDto(
        String nconst,
        String primaryName,
        Integer birthYear,
        Integer deathYear,
        Boolean isAlive
) {


    public static Person toPerson(PersonImportDto dto) {
        return Person.builder()
                .nconst(dto.nconst)
                .primaryName(dto.primaryName)
                .birthYear(dto.birthYear)
                .deathYear(dto.deathYear)
                .isAlive(dto.isAlive)
                .build();
    }


}
