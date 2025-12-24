package com.lobox.imdb.title.control;

import com.lobox.imdb.person.control.PersonService;
import com.lobox.imdb.title.control.dto.BestTitlesByYearDto;
import com.lobox.imdb.title.control.dto.TitleImportDto;
import com.lobox.imdb.title.control.dto.SameDirectorWriterTitleDto;
import com.lobox.imdb.title.control.dto.TitleWithTwoActorsDto;
import com.lobox.imdb.title.entity.Title;
import com.lobox.imdb.title.entity.repository.TitleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TitleServiceImpl implements TitleService {

    private final TitleRepository titleRepository;
    private final PersonService personService;

    private static final int BATCH_SIZE = 1_000;

    @Override
    @Transactional
    public void importTitles(List<TitleImportDto> batch) {
        List<Title> entityBatch = new ArrayList<>(BATCH_SIZE);

        for (TitleImportDto dto : batch) {
            entityBatch.add(buildTitle(dto));

            if (entityBatch.size() == BATCH_SIZE) {
                saveBatch(entityBatch);
            }
        }

        if (!entityBatch.isEmpty()) {
            saveBatch(entityBatch);
        }
    }

    private void saveBatch(List<Title> entityBatch) {
        titleRepository.saveAll(entityBatch);
        entityBatch.clear();
    }

    private Title buildTitle(TitleImportDto dto) {
        return Title.builder()
                .tconst(dto.getTconst())
                .titleType(dto.getTitleType())
                .primaryTitle(dto.getPrimaryTitle())
                .originalTitle(dto.getOriginalTitle())
                .isAdult(dto.getIsAdult())
                .startYear(dto.getStartYear())
                .endYear(dto.getEndYear())
                .runtimeMinutes(dto.getRuntimeMinutes())
                .genres(dto.getGenres())
                .build();
    }

    @Override
    @Transactional
    public void addCrew(List<TitleImportDto> batch) {
        Set<String> tconsts = batch.stream()
                .map(TitleImportDto::getTconst)
                .collect(Collectors.toSet());

        List<Title> titlesInDb = titleRepository.findAllById(tconsts);

        Map<String, Title> titleMap = titlesInDb.stream()
                .collect(Collectors.toMap(Title::getTconst, title -> title));

        List<Title> titlesToSave = new ArrayList<>(batch.size());

        for (TitleImportDto dto : batch) {
            Title title = titleMap.get(dto.getTconst());

            if (title == null) {
                title = Title.builder().tconst(dto.getTconst()).build();
                titleMap.put(dto.getTconst(), title);
            }

            title.setDirectors(addUniqueElements(title.getDirectors(), dto.getDirectors()));
            title.setWriters(addUniqueElements(title.getWriters(), dto.getWriters()));

            titlesToSave.add(title);
        }

        titleRepository.saveAll(titlesToSave);
    }

    @Override
    @Transactional
    public void addActors(List<TitleImportDto> batch) {
        Set<String> tconsts = batch.stream()
                .map(TitleImportDto::getTconst)
                .collect(Collectors.toSet());

        List<Title> titlesInDb = titleRepository.findAllById(tconsts);

        Map<String, Title> titleMap = titlesInDb.stream()
                .collect(Collectors.toMap(Title::getTconst, title -> title));

        List<Title> titlesToSave = new ArrayList<>(batch.size());

        for (TitleImportDto dto : batch) {
            Title title = titleMap.get(dto.getTconst());

            if (title == null) {
                title = Title.builder().tconst(dto.getTconst()).build();
                titleMap.put(dto.getTconst(), title);
            }

            title.setActors(addUniqueElements(title.getActors(), dto.getActors()));

            titlesToSave.add(title);
        }

        titleRepository.saveAll(titlesToSave);
    }

    @Override
    @Transactional
    public void addRatings(List<TitleImportDto> batch) {
        Set<String> tconsts = batch.stream()
                .map(TitleImportDto::getTconst)
                .collect(Collectors.toSet());

        List<Title> titlesInDb = titleRepository.findAllById(tconsts);

        Map<String, Title> titleMap = titlesInDb.stream()
                .collect(Collectors.toMap(Title::getTconst, title -> title));

        List<Title> titlesToSave = new ArrayList<>(batch.size());

        for (TitleImportDto dto : batch) {
            Title title = titleMap.get(dto.getTconst());

            if (title == null) {
                title = Title.builder().tconst(dto.getTconst()).build();
                titleMap.put(dto.getTconst(), title);
            }

            title.setAverageRating(dto.getAverageRating());
            title.setNumVotes(dto.getNumVotes());

            titlesToSave.add(title);
        }

        titleRepository.saveAll(titlesToSave);
    }

    private <T> Set<T> addUniqueElements(Set<T> existingSet, Set<T> newElements) {
        if (existingSet == null) {
            existingSet = new HashSet<>();
        }
        existingSet.addAll(newElements);
        return existingSet;
    }

    @Override
    public List<SameDirectorWriterTitleDto> findTitlesWithSameDirectorAndWriterAlive() {
        List<Title> candidates = titleRepository.findTitlesWithSameDirectorAndWriter();

        Set<String> nconstSet = candidates.stream()
                .map(t -> t.getDirectors().iterator().next())
                .collect(Collectors.toSet());

        Map<String, String> aliveNameMap = personService.checkAliveStatus(nconstSet);

        return candidates.stream()
                .filter(t -> aliveNameMap.containsKey(t.getDirectors().iterator().next()))
                .map(t -> {
                    String nconst = t.getDirectors().iterator().next();
                    return SameDirectorWriterTitleDto.from(t, aliveNameMap.get(nconst));
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<TitleWithTwoActorsDto> findTitlesWithTwoActors(String actor1, String actor2) {
        return titleRepository.findTitlesWithBothActors(actor1, actor2)
                .stream()
                .map(TitleWithTwoActorsDto::from)
                .collect(Collectors.toList());
    }

    public List<BestTitlesByYearDto> findBestTitlesByGenre(String genre) {
        List<Object[]> rows = titleRepository.findBestTitlesPerYearByGenre(genre);

        return rows.stream()
                .map(r -> new BestTitlesByYearDto(
                        ((Number) r[2]).intValue(),   // start_year
                        (String) r[0],                // tconst
                        (String) r[1],                // primary_title
                        r[3] != null ? ((Number) r[3]).doubleValue() : null, // average_rating
                        r[4] != null ? ((Number) r[4]).intValue() : null     // num_votes
                ))
                .collect(Collectors.toList());
    }
}
