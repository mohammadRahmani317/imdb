package com.lobox.imdb.title.control;

import com.lobox.imdb.title.control.dto.BestTitlesByYearDto;
import com.lobox.imdb.title.control.dto.TitleImportDto;
import com.lobox.imdb.title.control.dto.SameDirectorWriterTitleDto;
import com.lobox.imdb.title.control.dto.TitleWithTwoActorsDto;

import java.util.List;

public interface TitleService {

    List<SameDirectorWriterTitleDto> findTitlesWithSameDirectorAndWriterAlive();

    List<TitleWithTwoActorsDto> findTitlesWithTwoActors(String actor1, String actor2);

    List<BestTitlesByYearDto> findBestTitlesByGenre(String genre);

    void importTitles(List<TitleImportDto> batch);

    void addCrew(List<TitleImportDto> batch);

    void addActors(List<TitleImportDto> batch);

    void addRatings(List<TitleImportDto> batch);
}
